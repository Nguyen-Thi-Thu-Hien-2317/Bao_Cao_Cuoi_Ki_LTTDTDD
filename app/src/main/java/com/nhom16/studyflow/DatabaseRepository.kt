package com.nhom16.studyflow

import java.sql.Connection
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseRepository {
    private fun Connection.execute(sql: String, vararg args: Any): Int =
        prepareStatement(sql).use { p ->
            args.forEachIndexed { i, value -> p.setObject(i + 1, value) }
            p.executeUpdate()
        }

    private fun read(c: Connection): JSONObject {
        val subjects = JSONArray()
        val tasks = JSONArray()
        c.prepareStatement("SELECT d.MaDangKy,m.MaMonHoc,m.TenMonHoc,COALESCE(g.HoTen,N''),COALESCE(d.GhiChu,N'') FROM DangKyHoc d JOIN LopHocPhan l ON l.MaLop=d.MaLop JOIN MonHoc m ON m.MaMonHoc=l.MaMonHoc LEFT JOIN GiangVien g ON g.MaGV=l.MaGV WHERE d.MaTaiKhoan=1 ORDER BY d.MaDangKy").use { p ->
            p.executeQuery().use { r -> while (r.next()) subjects.put(JSONObject().put("id",r.getInt(1)).put("code",r.getString(2)).put("title",r.getString(3)).put("lecturer",r.getString(4)).put("note",r.getString(5))) }
        }
        c.prepareStatement("SELECT c.MaCongViec,c.MaDangKy,c.TieuDe,c.Deadline,c.MucUuTien,c.TrangThai,COALESCE(c.MoTa,N''),c.SoGioUocTinh,c.TienDo FROM CongViec c JOIN DangKyHoc d ON d.MaDangKy=c.MaDangKy WHERE d.MaTaiKhoan=1 ORDER BY c.MaCongViec").use { p ->
            p.executeQuery().use { r -> while (r.next()) tasks.put(JSONObject().put("id",r.getInt(1)).put("subjectId",r.getInt(2)).put("title",r.getString(3)).put("deadline",r.getDate(4).toString()).put("priority",r.getString(5)).put("status",r.getString(6)).put("description",r.getString(7)).put("hours",r.getInt(8)).put("progress",r.getInt(9))) }
        }
        return JSONObject().put("subjects",subjects).put("tasks",tasks)
    }
    private fun rows(data: JSONObject, name: String): Map<Int, JSONObject> {
        val a = data.getJSONArray(name)
        return (0 until a.length()).map { a.getJSONObject(it) }.associateBy { it.getInt("id") }
    }
    suspend fun sync(server: String, user: String, password: String, body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        DatabaseConnection.connect(server,user,password).use { c ->
            c.transactionIsolation = Connection.TRANSACTION_SERIALIZABLE
            c.autoCommit = false
            try {
                val old = read(c)
                if (body != null) {
                    check(old.toString() == body.getJSONObject("baseline").toString()) { "Dữ liệu đã thay đổi; tải lại SQL" }
                    val data = body.getJSONObject("data")
                    val before = rows(old,"subjects")
                    val after = rows(data,"subjects")
                    check(before.all { (id,s) -> after[id]?.toString() == s.toString() }) { "Chưa hỗ trợ sửa hoặc xóa đăng ký" }
                    val ids = before.keys.associateWith { it }.toMutableMap()
                    for ((id,s) in after.filterKeys { it !in before }) {
                        c.prepareStatement("INSERT INTO DangKyHoc(MaTaiKhoan,MaLop,GhiChu) OUTPUT INSERTED.MaDangKy SELECT TOP(1) 1,MaLop,? FROM LopHocPhan WHERE MaMonHoc=? ORDER BY MaLop").use { p ->
                            p.setString(1,s.getString("note")); p.setString(2,s.getString("code"))
                            p.executeQuery().use { r -> check(r.next()) { "Không tìm thấy môn học" }; ids[id]=r.getInt(1) }
                        }
                    }
                    val previous = rows(old,"tasks")
                    val next = rows(data,"tasks")
                    val owned = " AND MaDangKy IN (SELECT MaDangKy FROM DangKyHoc WHERE MaTaiKhoan=1)"
                    for (id in previous.keys - next.keys) check(c.execute("DELETE FROM CongViec WHERE MaCongViec=?"+owned,id)==1)
                    for ((id,t) in next) {
                        if (previous[id]?.toString()==t.toString()) continue
                        val progress=t.getInt("progress")
                        require(progress in 0..100)
                        val args=arrayOf<Any>(ids.getValue(t.getInt("subjectId")),t.getString("title"),java.sql.Date.valueOf(t.getString("deadline")),t.getString("priority"),t.getString("status"),t.getString("description"),t.getInt("hours"),progress,progress)
                        val count=if(id in previous) c.execute("UPDATE CongViec SET MaDangKy=?,TieuDe=?,Deadline=?,MucUuTien=?,TrangThai=?,MoTa=?,SoGioUocTinh=?,TienDo=?,NgayHoanThanh=CASE WHEN ?=100 THEN COALESCE(NgayHoanThanh,SYSDATETIME()) END WHERE MaCongViec=?"+owned,*args,id) else c.execute("INSERT INTO CongViec(MaDangKy,TieuDe,Deadline,MucUuTien,TrangThai,MoTa,SoGioUocTinh,TienDo,NgayHoanThanh) VALUES(?,?,?,?,?,?,?,?,CASE WHEN ?=100 THEN SYSDATETIME() END)",*args)
                        check(count==1)
                    }
                }
                val result=read(c)
                c.commit()
                result
            } catch (e: Exception) { c.rollback(); throw e }
        }
    }
}
