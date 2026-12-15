package com.nhom16.studyflow

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val vietnameseDate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
fun formatDate(iso: String): String = runCatching { LocalDate.parse(iso).format(vietnameseDate) }.getOrDefault(iso)
fun dateAfter(days: Long): String = LocalDate.now().plusDays(days).toString()

data class Subject(val id: Int, val code: String, val title: String, val lecturer: String, val note: String)
data class StudyTask(val id: Int, val subjectId: Int, val title: String, val deadline: String,
                     val priority: String, val status: String, val description: String, val hours: Int, val progress: Int = if(status == "Hoàn thành") 100 else 0)
data class Notice(val id: Int, val title: String, val message: String, val timestamp: String, val read: Boolean = false)
data class UserAccount(val id: Int, val name: String, val email: String, val role: String, val active: Boolean)
data class StudyRating(val id: Int, val subjectId: Int, val kind: String, val stars: Int, val tags: String, val anonymous: Boolean)

class AppData(private val context: Context) {
    private val prefs = context.getSharedPreferences("nhom16_studyflow_v1", Context.MODE_PRIVATE)
    val subjects = mutableStateListOf<Subject>()
    val tasks = mutableStateListOf<StudyTask>()
    val notices = mutableStateListOf<Notice>()
    val users = mutableStateListOf<UserAccount>()
    val ratings = mutableStateListOf<StudyRating>()
    val feedback = mutableStateListOf<String>()
    val toggles = mutableStateMapOf<String, Boolean>()

    var profileName by mutableStateOf("Nguyễn Thị Lan")
    var profileEmail by mutableStateOf("lan.nguyen@email.com")
    var goalPerWeek by mutableIntStateOf(5)
    var themeMode by mutableStateOf("Sáng")
    var preferredLanguage by mutableStateOf("Tiếng Việt")
    var dateFormat by mutableStateOf("dd/MM/yyyy")
    var reminderTime by mutableStateOf("Trước 2 giờ")
    var loggedRole by mutableStateOf("Sinh viên")
    var currentSubjectId by mutableIntStateOf(1)
    var currentTaskId by mutableIntStateOf(1)
    var currentNoticeId by mutableIntStateOf(1)
    var currentUserId by mutableIntStateOf(1)
    var ratingKind by mutableStateOf("Môn học")
    var ratingStars by mutableIntStateOf(5)
    var ratingAnonymous by mutableStateOf(true)
    val ratingTags = mutableStateListOf<String>()
    var widgetVoice by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var subjectSearch by mutableStateOf(false)
    var filterSubject by mutableIntStateOf(0)
    var filterStatus by mutableStateOf("Tất cả")
    var filterPriority by mutableStateOf("Tất cả")
    var sortMode by mutableStateOf("Deadline gần nhất")

    init {
        seed()
        prefs.getString("data", null)?.let { runCatching { readJson(it) } }
    }

    private fun seed() {
        subjects.addAll(listOf(
            Subject(1, "LTA101", "Lập trình Android", "Giảng viên A", "Lý thuyết và thực hành Kotlin"),
            Subject(2, "CSDL102", "Cơ sở dữ liệu", "Giảng viên B", "SQL Server và thiết kế CSDL"),
            Subject(3, "TKGD103", "Thiết kế giao diện", "Giảng viên C", "Figma và UX/UI")
        ))
        tasks.addAll(listOf(
            StudyTask(1,1,"Nộp bài thực hành Android",dateAfter(2),"Cao","Chưa hoàn thành","Hoàn thành bài thực hành và nộp đúng hạn",3),
            StudyTask(2,2,"Ôn tập cơ sở dữ liệu",dateAfter(4),"Vừa","Đang thực hiện","Ôn các câu truy vấn SQL",2),
            StudyTask(3,3,"Thiết kế giao diện mới",dateAfter(5),"Thấp","Chưa hoàn thành","Hoàn thiện Prototype Figma",4),
            StudyTask(4,1,"Bài tập Kotlin",dateAfter(-3),"Vừa","Hoàn thành","Thực hành lớp và Activity",2),
            StudyTask(5,1,"Thiết kế giao diện XML",dateAfter(-1),"Thấp","Hoàn thành","Giao diện bằng XML",1),
            StudyTask(6,1,"Thực hành Activity",dateAfter(1),"Vừa","Đang thực hiện","Kiểm thử ứng dụng",2),
            StudyTask(7,2,"Mô hình ERD",dateAfter(3),"Cao","Chưa hoàn thành","Vẽ mô hình cơ sở dữ liệu",3),
            StudyTask(8,3,"Wireframe môn học",dateAfter(-4),"Thấp","Hoàn thành","Phác thảo wireframe",1)
        ))
        notices.addAll(listOf(
            Notice(1,"Sắp đến hạn nộp bài","Bài tập Android sắp đến hạn nộp.","Hôm nay · 08:30"),
            Notice(2,"Hoàn thành công việc","Bạn đã hoàn thành bài tập Kotlin.","Hôm nay · 07:15"),
            Notice(3,"Nhắc nhở học tập","Kiểm tra kế hoạch và deadline trong tuần.","Hôm qua")
        ))
        users.addAll(listOf(
            UserAccount(1,"Nguyễn Thị Lan","lan.nguyen@email.com","Sinh viên",true),
            UserAccount(2,"Sinh viên A","sv.a@example.edu.vn","Sinh viên",true),
            UserAccount(3,"Sinh viên B","sv.b@example.edu.vn","Sinh viên",true),
            UserAccount(4,"Quản trị viên E","admin@example.edu.vn","Admin",true)
        ))
        toggles.putAll(mapOf(
            "Nhắc deadline" to true,"Sắp đến hạn" to true,"Quá hạn" to true,
            "Hoàn thành công việc" to true,"Ẩn danh đánh giá" to true,
            "Hiện thông tin hồ sơ" to false,"Cho phép thống kê cá nhân" to true,
            "Thông báo hệ thống" to true,"Cho phép đổi quyền" to false,"Xác nhận khóa tài khoản" to true
        ))
    }

    fun displayDate(iso:String): String = runCatching {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern(dateFormat))
    }.getOrDefault(iso)
    fun subject(id: Int = currentSubjectId): Subject = subjects.firstOrNull { it.id == id } ?: subjects.firstOrNull() ?: Subject(0,"","","","")
    fun task(id: Int = currentTaskId): StudyTask = tasks.firstOrNull { it.id == id } ?: tasks.firstOrNull() ?: StudyTask(0,0,"",dateAfter(0),"Vừa","Chưa hoàn thành","",1)
    fun user(id: Int = currentUserId): UserAccount = users.firstOrNull { it.id == id } ?: users.first()
    fun notice(id: Int = currentNoticeId): Notice = notices.firstOrNull { it.id == id } ?: notices.first()
    fun subjectTasks(id: Int): List<StudyTask> = tasks.filter { it.subjectId == id }
    fun completedCount() = tasks.count { it.status == "Hoàn thành" }
    fun progress(id: Int): Float {
        val list = subjectTasks(id)
        return if (list.isEmpty()) 0f else list.map { it.progress }.average().toFloat() / 100f
    }
    fun setToggle(key: String, value: Boolean) { toggles[key] = value; save() }
    fun toggle(key: String) = toggles[key] ?: false

    fun saveSubject(code: String, name: String, lecturer: String, note: String, editing: Boolean = false) {
        if (editing) {
            val ix = subjects.indexOfFirst { it.id == currentSubjectId }
            if (ix >= 0) subjects[ix] = Subject(currentSubjectId,code,name,lecturer,note)
        } else {
            val id = (subjects.maxOfOrNull { it.id } ?: 0) + 1
            subjects.add(Subject(id,code,name,lecturer,note)); currentSubjectId = id
        }
        save()
    }
    fun saveTask(title:String, subjectId:Int, deadline:String, priority:String, status:String, description:String, hours:Int, editing:Boolean=false) {
        if (editing) {
            val ix = tasks.indexOfFirst { it.id == currentTaskId }
            if (ix >= 0) tasks[ix] = StudyTask(currentTaskId,subjectId,title,deadline,priority,status,description,hours, if(status=="Hoàn thành") 100 else tasks[ix].progress.coerceAtMost(99))
        } else {
            val id = (tasks.maxOfOrNull { it.id } ?: 0) + 1
            tasks.add(StudyTask(id,subjectId,title,deadline,priority,status,description,hours)); currentTaskId=id
        }
        save()
    }
    fun updateTask(id: Int, change: (StudyTask) -> StudyTask) {
        val ix = tasks.indexOfFirst { it.id == id }
        if (ix >= 0) { val updated = change(tasks[ix]); tasks[ix] = updated.copy(progress=if(updated.status=="Hoàn thành") 100 else updated.progress.coerceIn(0,99)); save() }
    }
    fun updateUser(id: Int, change: (UserAccount) -> UserAccount) {
        val ix = users.indexOfFirst { it.id == id }
        if (ix >= 0) { users[ix] = change(users[ix]); save() }
    }
    fun review() {
        ratings.add(StudyRating((ratings.maxOfOrNull { it.id } ?: 0)+1,currentSubjectId,ratingKind,ratingStars,ratingTags.joinToString("; "),ratingAnonymous))
        save()
    }
    fun notifyAll(title: String, message: String) {
        notices.add(0, Notice((notices.maxOfOrNull { it.id } ?: 0)+1,title,message,"Vừa gửi",false)); save()
    }
    fun readNotice(id: Int) {
        val ix=notices.indexOfFirst { it.id == id }
        if (ix>=0) { notices[ix]=notices[ix].copy(read=true); save() }
    }

    fun widgetVisible(visible:Boolean) { prefs.edit().putBoolean("widget_visible",visible).apply(); save() }
    var sqlSession: Triple<String,String,String>? = null
    var sqlBusy by mutableStateOf(false)
    var sqlError by mutableStateOf("")
    var sqlRevision by mutableIntStateOf(0)
        private set
    private fun saveLocal() { prefs.edit().putString("data", exportJson()).apply(); StudyWidget.refresh(context) }
    fun save() {
        saveLocal()
        if (sqlSession != null && sqlBaseline != sqlData().toString()) {
            sqlBusy = true
            sqlRevision++
        }
    }
    suspend fun flushSql() {
        val (server,user,password) = sqlSession ?: return
        try {
            val baseline = JSONObject(sqlBaseline ?: error("Chưa tải SQL"))
            val data = sqlData()
            acceptSql(DatabaseRepository.sync(server,user,password,JSONObject().put("baseline",baseline).put("data",data)))
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) {
            sqlError = "Không xác nhận được lưu SQL: ${e.message}. Dữ liệu cục bộ được giữ. Thử lại hoặc đăng nhập lại để tải SQL."
        } finally { sqlBusy = false }
    }
    fun retrySql() { sqlError = ""; sqlBusy = true; sqlRevision++ }
    fun endSqlSession() { sqlSession = null; sqlError = "" }

    fun exportJson(): String = JSONObject().apply {
        put("profileName",profileName); put("profileEmail",profileEmail);put("goalPerWeek",goalPerWeek)
        put("themeMode",themeMode);put("preferredLanguage",preferredLanguage);put("dateFormat",dateFormat);put("reminderTime",reminderTime)
        put("toggles",JSONObject().apply{ toggles.forEach { (k,v) -> put(k,v) } })
        put("subjects",JSONArray().apply{ subjects.forEach { s -> put(JSONObject().apply{put("id",s.id);put("code",s.code);put("title",s.title);put("lecturer",s.lecturer);put("note",s.note)}) } })
        put("tasks",JSONArray().apply{ tasks.forEach { t -> put(JSONObject().apply{put("id",t.id);put("subjectId",t.subjectId);put("title",t.title);put("deadline",t.deadline);put("priority",t.priority);put("status",t.status);put("description",t.description);put("hours",t.hours);put("progress",t.progress)}) } })
        put("notices",JSONArray().apply{ notices.forEach { n -> put(JSONObject().apply{put("id",n.id);put("title",n.title);put("message",n.message);put("timestamp",n.timestamp);put("read",n.read)}) } })
        put("users",JSONArray().apply{ users.forEach { u -> put(JSONObject().apply{put("id",u.id);put("name",u.name);put("email",u.email);put("role",u.role);put("active",u.active)}) } })
        put("ratings",JSONArray().apply{ ratings.forEach { r -> put(JSONObject().apply{put("id",r.id);put("subjectId",r.subjectId);put("kind",r.kind);put("stars",r.stars);put("tags",r.tags);put("anonymous",r.anonymous)}) } })
        put("feedback",JSONArray().apply{ feedback.forEach { put(it) } })
    }.toString(2)

    fun importJson(text: String): Boolean = try {
        val root=JSONObject(text)
        if(!root.has("subjects") || !root.has("tasks")) false
        else { readJson(root.toString()); save(); true }
    } catch (_: Exception) { false }
    private fun readJson(text: String) {
        val root=JSONObject(text)
        profileName=root.optString("profileName",profileName);profileEmail=root.optString("profileEmail",profileEmail)
        goalPerWeek=root.optInt("goalPerWeek",goalPerWeek); themeMode=root.optString("themeMode",themeMode)
        preferredLanguage=root.optString("preferredLanguage",preferredLanguage);dateFormat=root.optString("dateFormat",dateFormat)
        reminderTime=root.optString("reminderTime",reminderTime)
        root.optJSONObject("toggles")?.let { j -> j.keys().forEach { toggles[it]=j.optBoolean(it) } }
        root.optJSONArray("subjects")?.let { a -> subjects.clear(); a.forEachObject { j -> subjects.add(Subject(j.getInt("id"),j.getString("code"),j.getString("title"),j.getString("lecturer"),j.optString("note"))) } }
        root.optJSONArray("tasks")?.let { a -> tasks.clear(); a.forEachObject { j -> tasks.add(StudyTask(j.getInt("id"),j.getInt("subjectId"),j.getString("title"),j.getString("deadline"),j.getString("priority"),j.getString("status"),j.optString("description"),j.optInt("hours",2),j.optInt("progress",if(j.optString("status")=="Hoàn thành")100 else 0).coerceIn(0,100))) } }
        root.optJSONArray("notices")?.let { a -> notices.clear(); a.forEachObject { j -> notices.add(Notice(j.getInt("id"),j.getString("title"),j.getString("message"),j.optString("timestamp"),j.optBoolean("read"))) } }
        root.optJSONArray("users")?.let { a -> users.clear(); a.forEachObject { j -> users.add(UserAccount(j.getInt("id"),j.getString("name"),j.getString("email"),j.getString("role"),j.optBoolean("active",true))) } }
        root.optJSONArray("ratings")?.let { a -> ratings.clear(); a.forEachObject { j -> ratings.add(StudyRating(j.getInt("id"),j.getInt("subjectId"),j.getString("kind"),j.getInt("stars"),j.optString("tags"),j.optBoolean("anonymous"))) } }
        root.optJSONArray("feedback")?.let { a -> feedback.clear(); for(i in 0 until a.length())feedback.add(a.getString(i)) }
    }
    var sqlBaseline by mutableStateOf<String?>(prefs.getString("sql_baseline",null))
        private set
    fun sqlData(): JSONObject = JSONObject(exportJson()).let { root ->
        JSONObject().put("subjects",root.getJSONArray("subjects")).put("tasks",root.getJSONArray("tasks"))
    }
    fun acceptSql(data: JSONObject) {
        readJson(data.toString())
        currentSubjectId=subjects.firstOrNull()?.id ?: 0
        currentTaskId=tasks.firstOrNull()?.id ?: 0
        sqlBaseline=data.toString()
        prefs.edit().putString("sql_baseline",sqlBaseline).apply()
        saveLocal()
    }
    fun clearFinished() { tasks.removeAll { it.status=="Hoàn thành" };save() }
}

private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
    for (i in 0 until length()) block(getJSONObject(i))
}
