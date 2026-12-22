package com.nhom16.studyflow

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(s:AppData,go:(Int)->Unit) {
    SurfaceCard(tint=Palette.LightBlue) {
        Icon(Icons.Outlined.Settings,null,tint=Palette.Blue)
        AppText("Tập trung vào việc học",size=20.sp,weight=FontWeight.Bold)
        AppText("Điều chỉnh giao diện, nhắc nhở, mục tiêu và tài khoản trong một nơi.")
    }
    SectionTitle("Tùy chỉnh")
    ActionRow("Giao diện ứng dụng",Icons.Outlined.DarkMode,{go(30)},"Sáng / Tối / Theo hệ thống")
    ActionRow("Cài đặt nhắc nhở",Icons.Outlined.NotificationsNone,{go(31)})
    ActionRow("Cài đặt nâng cao",Icons.Outlined.Tune,{go(32)},"Bảo mật, dữ liệu, mục tiêu học tập")
    ActionRow("Trung tâm thông báo",Icons.Outlined.Email,{go(27)})
    SectionTitle("Tài khoản")
    ActionRow("Hồ sơ cá nhân",Icons.Outlined.PersonOutline,{go(39)})
    ActionRow("Đăng xuất",Icons.Outlined.Logout,{go(45)},"Kết thúc phiên Sinh viên",Palette.Red)
    SurfaceCard(tint=Palette.LightBlue) {
        AppText("Ngôn ngữ: ${s.preferredLanguage}")
        AppText("Định dạng ngày: ${s.dateFormat}")
    }
}

@Composable
fun AppearanceScreen(s:AppData) {
    SectionTitle("Chế độ giao diện")
    listOf("Sáng","Tối","Hệ thống").forEach { value ->
        SurfaceCard(onClick={s.themeMode=value;s.save()},tint=if(s.themeMode==value)Palette.LightBlue else Color.White) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Icon(if(value=="Tối")Icons.Outlined.DarkMode else if(value=="Sáng")Icons.Outlined.LightMode else Icons.Outlined.PhoneAndroid,
                    null,tint=Palette.Blue)
                AppText(value,Modifier.weight(1f),weight=FontWeight.Bold)
                RadioButton(selected=s.themeMode==value,onClick={s.themeMode=value;s.save()})
            }
        }
    }
    SurfaceCard(tint=Palette.LightBlue) {AppText("Đã chọn: ${s.themeMode}. Giao diện thay đổi khi chọn chế độ.",color=Palette.Blue)}
}

@Composable
fun RemindersScreen(s:AppData) {
    SurfaceCard(tint=Palette.LightBlue) {
        Icon(Icons.Outlined.NotificationsActive,null,tint=Palette.Blue)
        AppText("Nhắc deadline",size=19.sp,weight=FontWeight.Bold)
        AppText("Lựa chọn được lưu trên máy. Chưa có dịch vụ push notification nền.")
    }
    LabeledSwitch("Bật nhắc deadline",s.toggle("Nhắc deadline"),{s.setToggle("Nhắc deadline",it)})
    SectionTitle("Thời điểm nhắc")
    listOf("Trước 1 ngày","Trước 2 giờ","Trước 30 phút").forEach { time ->
        ChoicePill(time,time==s.reminderTime,{s.reminderTime=time;s.save()})
    }
    SectionTitle("Nhận thông báo khi")
    listOf("Sắp đến hạn","Quá hạn","Hoàn thành công việc").forEach {label->
        LabeledSwitch(label,s.toggle(label),{s.setToggle(label,it)})
        HorizontalDivider(color=Palette.Border)
    }
    SurfaceCard {AppText("Thao tác đã được lưu. Để nhận thông báo đúng giờ khi tắt ứng dụng cần tích hợp WorkManager/AlarmManager.",color=Palette.Muted)}
}

@Composable
fun AdvancedSettingsScreen(go:(Int)->Unit) {
    SectionTitle("Cài đặt nâng cao")
    ActionRow("Mục tiêu học tập",Icons.Outlined.Flag,{go(33)},"Chỉ tiêu hoàn thành trong tuần",Palette.Purple)
    ActionRow("Quyền riêng tư",Icons.Outlined.Shield,{go(34)},"Ẩn danh đánh giá và dữ liệu hồ sơ",Palette.Blue)
    ActionRow("Ngôn ngữ & định dạng",Icons.Outlined.Language,{go(35)})
    ActionRow("Dữ liệu & sao lưu",Icons.Outlined.Backup,{go(36)},"Xuất và nhập dữ liệu JSON",Palette.Teal)
    ActionRow("Trợ giúp & góp ý",Icons.Outlined.HelpOutline,{go(37)})
    ActionRow("Xác nhận thao tác",Icons.Outlined.DeleteSweep,{go(38)},"Dọn công việc đã hoàn thành",Palette.Red)
}

@Composable
fun LearningGoalScreen(s:AppData) {
    var goalText by remember {mutableStateOf("${s.goalPerWeek}")}
    SurfaceCard(tint=Palette.LightPurple) {
        Icon(Icons.Outlined.Flag,null,tint=Palette.Purple)
        AppText("Mục tiêu học tập tuần",size=19.sp,weight=FontWeight.Bold)
        AppText("Đặt chỉ tiêu số công việc cần hoàn thành mỗi tuần.")
    }
    AppField("Số việc mục tiêu mỗi tuần",goalText,{goalText=it.filter(Char::isDigit)},keyboard=KeyboardType.Number)
    SurfaceCard {
        AppText("Mục tiêu hiện tại: ${s.goalPerWeek} công việc",weight=FontWeight.Bold)
        val pct=(s.completedCount().toFloat()/s.goalPerWeek.coerceAtLeast(1)).coerceAtMost(1f)
        ProgressBar(pct,Palette.Purple)
        AppText("${s.completedCount()} công việc đã hoàn thành (tổng trên thiết bị).",color=Palette.Muted)
    }
    AppButton("Lưu mục tiêu",{
        s.goalPerWeek=goalText.toIntOrNull()?.coerceIn(1,100) ?: 5;s.save()
    },Modifier.fillMaxWidth(),Palette.Purple)
}

@Composable
fun PrivacyScreen(s:AppData,go:(Int)->Unit) {
    SurfaceCard(tint=Palette.LightBlue) {
        Icon(Icons.Outlined.Security,null,tint=Palette.Blue)
        AppText("Quyền riêng tư",size=19.sp,weight=FontWeight.Bold)
        AppText("Tất cả dữ liệu của bản demo được lưu trong bộ nhớ ứng dụng trên thiết bị.")
    }
    listOf("Ẩn danh đánh giá","Hiện thông tin hồ sơ","Cho phép thống kê cá nhân").forEach{key->
        LabeledSwitch(key,s.toggle(key),{s.setToggle(key,it)})
        HorizontalDivider(color=Palette.Border)
    }
    SoftButton("Dữ liệu & sao lưu",{go(36)},Modifier.fillMaxWidth(),Palette.Blue)
    SurfaceCard {AppText("Bản demo không gửi dữ liệu cá nhân lên máy chủ.",color=Palette.Muted)}
}

@Composable
fun LanguageScreen(s:AppData) {
    SectionTitle("Ngôn ngữ hiển thị")
    listOf("Tiếng Việt","English (gắn nhãn)").forEach{key->
        ChoicePill(key,s.preferredLanguage==key,{s.preferredLanguage=key;s.save()})
    }
    SectionTitle("Định dạng ngày")
    listOf("dd/MM/yyyy","yyyy-MM-dd","MM/dd/yyyy").forEach { format ->
        ChoicePill(format,s.dateFormat==format,{s.dateFormat=format;s.save()},Palette.Teal)
    }
    SurfaceCard(tint=Palette.LightAmber) {
        AppText("Ngôn ngữ/định dạng được lưu vào cài đặt. Nội dung ứng dụng hiện triển khai bằng tiếng Việt; bản dịch tiếng Anh chưa được cung cấp.",color=Palette.Amber)
    }
}

@Composable
fun BackupScreen(s:AppData) {
    val context= LocalContext.current
    var text by remember {mutableStateOf("")}
    SurfaceCard(tint=Palette.LightGreen) {
        Icon(Icons.Outlined.CloudUpload,null,tint=Palette.Teal)
        AppText("Sao lưu dữ liệu học tập",size=19.sp,weight=FontWeight.Bold)
        AppText("Xuất JSON bằng Android Sharesheet; có thể sao chép lại nội dung để khôi phục.")
    }
    AppButton("Chia sẻ bản sao lưu JSON",{
        val send=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_SUBJECT,"Nhom16 StudyFlow backup");putExtra(Intent.EXTRA_TEXT,s.exportJson())}
        context.startActivity(Intent.createChooser(send,"Lưu hoặc chia sẻ dữ liệu"))
    },Modifier.fillMaxWidth(),Palette.Teal)
    SectionTitle("Nhập dữ liệu JSON")
    AppField("Dán JSON đã sao lưu",text,{text=it},singleLine=false)
    AppButton("Khôi phục từ JSON",{
        Toast.makeText(context,if(s.importJson(text))"Đã khôi phục dữ liệu" else "JSON không hợp lệ",Toast.LENGTH_LONG).show()
    },Modifier.fillMaxWidth(),enabled=text.isNotBlank())
    SurfaceCard {AppText("Chú ý: Khôi phục sẽ thay nội dung công việc, môn học, đánh giá và cài đặt hiện tại.",color=Palette.Muted)}
}

@Composable
fun HelpScreen(s:AppData) {
    val context=LocalContext.current
    var question by remember {mutableStateOf("")}
    var showFaq by remember {mutableStateOf("Cách thêm công việc")}
    SectionTitle("Câu hỏi thường gặp")
    val faq=mapOf(
        "Cách thêm công việc" to "Mở tab Công việc, nhấn dấu +, nhập tên, môn học và deadline rồi Lưu.",
        "Đánh giá môn học" to "Mở Môn học → Chi tiết môn học → Đánh giá môn học hoặc giảng viên.",
        "Xem ngày bận" to "Mở Công việc → Radar tải học tập để xem số giờ dự kiến theo ngày."
    )
    faq.forEach{(key,value)->
        SurfaceCard(onClick={showFaq=if(showFaq==key)"" else key}) {
            AppText(key,weight=FontWeight.Bold)
            if(showFaq==key)AppText(value,color=Palette.Muted)
        }
    }
    SectionTitle("Gửi góp ý trong ứng dụng")
    AppField("Nội dung góp ý",question,{question=it},singleLine=false)
    AppButton("Lưu góp ý",{
        s.feedback.add(question.trim());s.save();question=""
        Toast.makeText(context,"Đã lưu góp ý trên thiết bị",Toast.LENGTH_SHORT).show()
    },Modifier.fillMaxWidth(),enabled=question.isNotBlank())
    if(s.feedback.isNotEmpty()) {
        SectionTitle("Góp ý đã lưu")
        s.feedback.takeLast(3).forEach{SurfaceCard{AppText(it)}}
    }
}

@Composable
fun ConfirmActionScreen(s:AppData,go:(Int)->Unit) {
    val context=LocalContext.current
    var dialog by remember {mutableStateOf(false)}
    SurfaceCard(tint=Palette.LightRed) {
        Icon(Icons.Outlined.WarningAmber,null,tint=Palette.Red)
        AppText("Dọn các công việc đã hoàn thành",size=19.sp,weight=FontWeight.Bold)
        AppText("Có ${s.completedCount()} công việc đã hoàn thành. Việc xóa này sẽ thay đổi thống kê trên máy.")
    }
    AppButton("Xóa công việc đã hoàn thành",{dialog=true},Modifier.fillMaxWidth(),Palette.Red,
        enabled=s.completedCount()>0)
    SoftButton("Quay lại Cài đặt nâng cao",{go(32)},Modifier.fillMaxWidth())
    if(dialog) AlertDialog(onDismissRequest={dialog=false},title={AppText("Xác nhận thao tác",size=19.sp,weight=FontWeight.Bold)},
        text={AppText("Bạn có chắc muốn xóa ${s.completedCount()} công việc đã hoàn thành?")},
        confirmButton={TextButton(onClick={s.clearFinished();dialog=false;Toast.makeText(context,"Đã dọn công việc",Toast.LENGTH_SHORT).show()}){AppText("Xóa",color=Palette.Red)}},
        dismissButton={TextButton(onClick={dialog=false}){AppText("Hủy")}})
}

@Composable
fun ProfileScreen(s:AppData) {
    var name by remember{mutableStateOf(s.profileName)}
    var email by remember{mutableStateOf(s.profileEmail)}
    val context=LocalContext.current
    SurfaceCard(tint=Palette.LightPurple) {
        Icon(Icons.Outlined.AccountCircle,null,Modifier.size(48.dp),tint=Palette.Purple)
        AppText(s.profileName,size=21.sp,weight=FontWeight.Bold)
        AppText("Vai trò: Sinh viên",color=Palette.Muted)
    }
    AppField("Họ và tên",name,{name=it})
    AppField("Email",email,{email=it},keyboard=KeyboardType.Email)
    AppButton("Lưu thông tin cá nhân",{
        s.profileName=name;s.profileEmail=email;s.save()
        Toast.makeText(context,"Đã lưu hồ sơ",Toast.LENGTH_SHORT).show()
    },Modifier.fillMaxWidth(),enabled=name.isNotBlank() && email.contains("@"))
    SurfaceCard {AppText("Tổng môn học: ${s.subjects.size}");AppText("Tổng công việc: ${s.tasks.size}");AppText("Đã hoàn thành: ${s.completedCount()}")}
}

@Composable
fun StudentLogoutScreen(s:AppData,go:(Int)->Unit,logout:()->Unit) {
    SurfaceCard(tint=Palette.LightRed) {
        Icon(Icons.Outlined.Logout,null,Modifier.size(36.dp),tint=Palette.Red)
        AppText("Xác nhận đăng xuất",size=21.sp,weight=FontWeight.Bold)
        AppText("Kết thúc phiên làm việc và trở về màn hình Đăng nhập? Các dữ liệu đã lưu vẫn được giữ trên thiết bị.")
    }
    SurfaceCard {
        AppText("Tài khoản hiện tại",color=Palette.Muted)
        AppText(s.profileName,weight=FontWeight.Bold)
        AppText(s.profileEmail,color=Palette.Muted)
    }
    ActionRow("Thông tin hồ sơ",Icons.Outlined.PersonOutline,{go(39)})
    ActionRow("Quyền riêng tư",Icons.Outlined.Shield,{go(34)})
    AppButton("Đăng xuất",logout,Modifier.fillMaxWidth(),Palette.Red)
    SoftButton("Hủy và quay lại Cài đặt",{go(29)},Modifier.fillMaxWidth())
}
// Cập nhật cấu hình cá nhân và cài đặt
