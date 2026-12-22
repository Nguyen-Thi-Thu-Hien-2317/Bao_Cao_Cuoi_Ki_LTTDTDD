package com.nhom16.studyflow

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdminDashboardScreen(s:AppData,go:(Int)->Unit) {
    SurfaceCard(tint=Palette.LightPurple) {
        AppText("Trung tâm quản trị",size=21.sp,weight=FontWeight.Bold,color=Palette.Purple)
        AppText("Quản lý tài khoản, thông báo và hoạt động hệ thống.")
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Metric("${s.users.size}","Người dùng",Palette.Blue,Modifier.weight(1f))
        Metric("${s.users.count{it.role=="Sinh viên"}}","Sinh viên",Palette.Green,Modifier.weight(1f))
        Metric("${s.users.count{it.role=="Admin"}}","Admin",Palette.Purple,Modifier.weight(1f))
    }
    SectionTitle("Hoạt động gần đây")
    s.notices.take(3).forEach {n ->
        SurfaceCard(onClick={s.currentNoticeId=n.id;go(43)}) {
            AppText(n.title,weight=FontWeight.Bold)
            AppText(n.message,color=Palette.Muted)
            AppText(n.timestamp,color=Palette.Muted,size=13.sp)
        }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)){SoftButton("Quản lý người dùng",{go(41)},Modifier.fillMaxWidth())}
        Box(Modifier.weight(1f)){AppButton("Thông báo hệ thống",{go(43)},Modifier.fillMaxWidth())}
    }
    ActionRow("Cài đặt dành cho Admin",Icons.Outlined.Settings,{go(44)},"Quyền và cấu hình quản trị",Palette.Purple)
}

@Composable
fun UserManagementScreen(s:AppData,go:(Int)->Unit) {
    var search by remember { mutableStateOf("") }
    var filter by remember {mutableStateOf("Tất cả")}
    AppField("Tìm kiếm người dùng",search,{search=it})
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Tất cả","Sinh viên","Admin").forEach{ChoicePill(it,it==filter,{filter=it},Palette.Purple)}
    }
    SectionTitle("Danh sách tài khoản (${s.users.size})")
    s.users.filter{(filter=="Tất cả"||it.role==filter) && (it.name.contains(search,true)||it.email.contains(search,true))}.forEach{u ->
        SurfaceCard(onClick={s.currentUserId=u.id;go(42)}) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                AppText(u.name,modifier=Modifier.weight(1f),weight=FontWeight.Bold)
                TinyBadge(u.role,if(u.role=="Admin")Palette.Purple else Palette.Green)
            }
            AppText(u.email,color=Palette.Muted)
            AppText(if(u.active)"Đang hoạt động" else "Đã khóa",color=if(u.active)Palette.Green else Palette.Red)
        }
    }
    ActionRow("Cài đặt quản trị",Icons.Outlined.Settings,{go(44)})
}

@Composable
fun UserDetailScreen(s:AppData,go:(Int)->Unit) {
    val u=s.user()
    val context=LocalContext.current
    var selectedRole by remember(u.id){mutableStateOf(u.role)}
    var active by remember(u.id){mutableStateOf(u.active)}
    SurfaceCard(tint=Palette.LightBlue) {
        Icon(Icons.Outlined.PersonOutline,null,Modifier.size(35.dp),tint=Palette.Blue)
        AppText(u.name,size=21.sp,weight=FontWeight.Bold)
        AppText(u.email,color=Palette.Muted)
    }
    SurfaceCard {
        AppText("Mã người dùng: ${u.id}")
        AppText("Vai trò hiện tại: ${u.role}")
        AppText("Trạng thái: ${if(u.active)"Hoạt động" else "Đã khóa"}")
    }
    SectionTitle("Quản lý quyền truy cập")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        ChoicePill("Sinh viên",selectedRole=="Sinh viên",{selectedRole="Sinh viên"})
        ChoicePill("Admin",selectedRole=="Admin",{selectedRole="Admin"},Palette.Purple)
    }
    LabeledSwitch("Cho phép tài khoản hoạt động",active,{active=it})
    SurfaceCard(tint=Palette.LightAmber){AppText("Dữ liệu phân quyền chỉ được lưu cục bộ trong bản demo. Không áp dụng lên máy chủ thực.",color=Palette.Amber)}
    AppButton("Lưu thay đổi",{
        s.updateUser(u.id){it.copy(role=selectedRole,active=active)}
        Toast.makeText(context,"Đã cập nhật người dùng",Toast.LENGTH_SHORT).show()
        go(41)
    },Modifier.fillMaxWidth(),Palette.Purple)
}

@Composable
fun AdminNoticesScreen(s:AppData,go:(Int)->Unit) {
    val context=LocalContext.current
    var title by remember{mutableStateOf("")}
    var message by remember{mutableStateOf("")}
    SectionTitle("Thông báo gần đây")
    s.notices.take(4).forEach{n ->
        SurfaceCard {
            AppText(n.title,weight=FontWeight.Bold)
            AppText(n.message,color=Palette.Muted)
            AppText(n.timestamp,color=Palette.Muted,size=13.sp)
        }
    }
    SectionTitle("Tạo thông báo mới")
    AppField("Tiêu đề",title,{title=it})
    AppField("Nội dung thông báo",message,{message=it},singleLine=false)
    SurfaceCard(tint=Palette.LightBlue){AppText("Người nhận: tất cả sinh viên (dữ liệu mẫu)",color=Palette.Blue)}
    AppButton("Gửi thông báo",{
        s.notifyAll(title.trim(),message.trim());title="";message=""
        Toast.makeText(context,"Đã tạo thông báo trong ứng dụng",Toast.LENGTH_SHORT).show()
    },Modifier.fillMaxWidth(),enabled=title.isNotBlank()&&message.isNotBlank())
    ActionRow("Danh sách người dùng",Icons.Outlined.People,{go(41)})
}

@Composable
fun AdminSettingsScreen(s:AppData,go:(Int)->Unit,logout:()->Unit) {
    var confirmLogout by remember {mutableStateOf(false)}
    val context=LocalContext.current
    SurfaceCard(tint=Palette.LightPurple) {
        Icon(Icons.Outlined.AdminPanelSettings,null,Modifier.size(39.dp),tint=Palette.Purple)
        AppText("Quản trị hệ thống",size=20.sp,weight=FontWeight.Bold,color=Palette.Purple)
        AppText("Cấu hình và truy cập các chức năng dành riêng cho Admin.")
    }
    SectionTitle("Thiết lập nhanh")
    ActionRow("Phân quyền người dùng",Icons.Outlined.People,{go(41)},"Xem, đổi vai trò và khóa tài khoản",Palette.Purple)
    ActionRow("Thông báo hệ thống",Icons.Outlined.NotificationsActive,{go(43)},"Tạo thông báo cho sinh viên",Palette.Teal)
    ActionRow("Tổng quan hoạt động",Icons.Outlined.BarChart,{go(40)})
    SectionTitle("Tùy chọn hệ thống")
    listOf("Thông báo hệ thống","Cho phép đổi quyền","Xác nhận khóa tài khoản").forEach{key->
        LabeledSwitch(key,s.toggle(key),{s.setToggle(key,it)})
        HorizontalDivider(color=Palette.Border)
    }
    AppButton("Lưu cài đặt Admin",{
        s.save();Toast.makeText(context,"Đã lưu cài đặt Admin",Toast.LENGTH_SHORT).show()
    },Modifier.fillMaxWidth(),Palette.Purple)
    SoftButton("Đăng xuất Admin",{confirmLogout=true},Modifier.fillMaxWidth(),Palette.Red)
    if(confirmLogout) AlertDialog(onDismissRequest={confirmLogout=false},
        title={AppText("Đăng xuất Admin",size=19.sp,weight=FontWeight.Bold)},
        text={AppText("Kết thúc phiên quản trị và quay về màn hình Đăng nhập?")},
        confirmButton={TextButton(onClick={confirmLogout=false;logout()}){AppText("Đăng xuất",color=Palette.Red)}},
        dismissButton={TextButton(onClick={confirmLogout=false}){AppText("Hủy")}})
}

// C?p nh?t giao di?n Admin
