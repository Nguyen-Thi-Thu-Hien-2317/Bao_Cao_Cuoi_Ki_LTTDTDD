package com.nhom16.studyflow

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Palette {
    val Blue = Color(0xFF2464E8)
    val Teal = Color(0xFF008F84)
    val Amber = Color(0xFFAE6419)
    val Purple = Color(0xFF7750C9)
    val Red = Color(0xFFED4D67)
    val Green = Color(0xFF0AA77B)
    val Ink = Color(0xFF1C2D4C)
    val Muted = Color(0xFF7F91AB)
    val Back = Color(0xFFF6F8FD)
    val Border = Color(0xFFE4EAF3)
    val LightBlue = Color(0xFFE8F0FF)
    val LightGreen = Color(0xFFE4F8F1)
    val LightRed = Color(0xFFFFEDF0)
    val LightAmber = Color(0xFFFFF1DC)
    val LightPurple = Color(0xFFF3EDFF)
}

fun pageBackgroundFor(route: Int): Color = when (route) {
    in 3..4 -> Color(0xFFF4FCFA)    // Môn học – xanh ngọc Figma
    5, in 6..17 -> Color(0xFFFFFBF5) // Chi tiết môn/đánh giá – kem
    in 18..24 -> Color(0xFFFFF8F9)  // Công việc/deadline – hồng nhạt
    in 25..26 -> Color(0xFFF8F7FF)  // Thống kê – tím nhạt
    in 27..28 -> Color(0xFFFFFAFB)  // Thông báo – hồng nhạt
    in 40..44 -> Color(0xFFF8F7FF)  // Admin – tím
    else -> Palette.Back
}

fun lightFor(route: Int): Color = when (route) {
    in 3..4 -> Palette.LightGreen
    5, in 6..17 -> Palette.LightAmber
    in 18..24 -> Palette.LightRed
    in 25..26 -> Palette.LightPurple
    in 27..28 -> Palette.LightRed
    in 29..39, 45 -> Palette.LightBlue
    in 40..44 -> Palette.LightPurple
    else -> Palette.LightBlue
}

fun accentFor(route: Int): Color = when (route) {
    in 3..4 -> Palette.Teal
    5, in 6..17 -> Palette.Amber
    in 18..24 -> Palette.Red
    in 25..26 -> Palette.Purple
    in 27..28 -> Palette.Red
    in 29..39,45 -> Palette.Blue
    in 40..44 -> Palette.Purple
    else -> Palette.Blue
}

fun titleFor(route: Int): String = if(route==46) "Kết quả tìm kiếm" else if(route==47) "Danh mục môn học" else arrayOf(
    "Đăng nhập và phân quyền", "Trang chủ", "Môn học", "Thêm / Sửa môn học", "Chi tiết môn học",
    "Đánh giá môn học · 1 sao", "Đánh giá môn học · 2 sao", "Đánh giá môn học · 3 sao", "Đánh giá môn học · 4 sao", "Đánh giá môn học · 5 sao",
    "Đánh giá giảng viên · 1 sao", "Đánh giá giảng viên · 2 sao", "Đánh giá giảng viên · 3 sao", "Đánh giá giảng viên · 4 sao", "Đánh giá giảng viên · 5 sao",
    "Xác nhận đánh giá", "Tổng hợp đánh giá", "Công việc", "Thêm / Sửa công việc", "Chi tiết công việc", "Lịch / Deadline", "Lọc / Sắp xếp công việc", "Radar tải học tập", "Gợi ý giảm tải",
    "Thống kê", "Tiến độ học tập tuần", "Trung tâm thông báo", "Chi tiết thông báo", "Cài đặt ứng dụng", "Giao diện ứng dụng", "Cài đặt nhắc nhở", "Cài đặt nâng cao", "Mục tiêu học tập", "Quyền riêng tư", "Ngôn ngữ & định dạng", "Dữ liệu & sao lưu", "Trợ giúp & góp ý", "Xác nhận thao tác", "Hồ sơ cá nhân", "Dashboard Admin", "Quản lý người dùng", "Chi tiết người dùng", "Quản lý thông báo hệ thống", "Cài đặt Admin", "Đăng xuất Sinh viên"
)[(route - 1).coerceIn(0,44)]

fun subtitleFor(route: Int): String = when (route) {
    2 -> "Kế hoạch học tập và deadline hôm nay"
    3 -> "Quản lý lịch học, tiến độ và công việc"
    4 -> "Điền thông tin môn học"
    5 -> "Tổng quan công việc và tiến độ môn học"
    in 6..15 -> "Chia sẻ trải nghiệm học tập của bạn"
    18 -> "Quản lý công việc, lịch và hạn hoàn thành"
    23 -> "Phân tích mật độ và mức tải công việc"
    25 -> "Theo dõi thành tích theo tuần và môn học"
    29 -> "Tùy chỉnh trải nghiệm học tập"
    40 -> "Tổng quan người dùng và hoạt động"
    44 -> "Thiết lập riêng cho quản trị viên"
    else -> "Ứng dụng quản lý công việc học tập"
}

@Composable
fun AppText(
    text: String, modifier: Modifier = Modifier, size: TextUnit = 14.sp,
    color: Color = Palette.Ink, weight: FontWeight = FontWeight.Normal,
    align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE
) {
    Text(text, modifier, color=color, fontFamily=FontFamily.Serif, fontWeight=weight,
        fontSize=size, lineHeight=(size.value*1.35f).sp, textAlign=align,
        maxLines=maxLines, overflow=TextOverflow.Ellipsis)
}

@Composable
fun SectionTitle(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
        AppText(text, size=17.sp, weight=FontWeight.Bold, modifier=Modifier.weight(1f))
        if (action!=null && onAction!=null) TextButton(onClick=onAction, contentPadding=PaddingValues(0.dp)) {
            AppText(action, color=Palette.Blue, size=13.sp, weight=FontWeight.SemiBold)
        }
    }
}

@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier, tint: Color = Color.White,
    onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit
) {
    val m = if (onClick!=null) modifier.fillMaxWidth().clickable(onClick=onClick) else modifier.fillMaxWidth()
    Surface(modifier=m, shape=RoundedCornerShape(16.dp), color=tint,
        shadowElevation=if (tint==Color.White) 1.dp else 0.dp,
        border=BorderStroke(1.dp, if(tint==Color.White)Palette.Border else tint)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement=Arrangement.spacedBy(8.dp), content=content)
    }
}

@Composable
fun AppButton(label:String, onClick:()->Unit, modifier:Modifier=Modifier, accent:Color=Palette.Blue, enabled:Boolean=true) {
    Button(onClick=onClick, modifier=modifier.heightIn(min=48.dp), enabled=enabled,
        shape=RoundedCornerShape(12.dp),
        colors=ButtonDefaults.buttonColors(containerColor=accent,contentColor=Color.White)) {
        AppText(label,color=Color.White,weight=FontWeight.SemiBold, size=14.sp,align=TextAlign.Center)
    }
}

@Composable
fun SoftButton(label:String,onClick:()->Unit,modifier:Modifier=Modifier,color:Color=Palette.Blue) {
    Surface(modifier=modifier.heightIn(min=46.dp).clickable(onClick=onClick),shape=RoundedCornerShape(12.dp), color=color.copy(alpha=.09f)) {
        Box(Modifier.padding(horizontal=12.dp,vertical=10.dp),contentAlignment=Alignment.Center) {
            AppText(label, color=color, weight=FontWeight.SemiBold, size=14.sp,align=TextAlign.Center)
        }
    }
}

@Composable
fun Metric(number:String, label:String, color:Color, modifier:Modifier=Modifier) {
    Surface(modifier=modifier.heightIn(min=83.dp),shape=RoundedCornerShape(13.dp),color=color.copy(alpha=.09f)) {
        Column(Modifier.fillMaxHeight().padding(horizontal=10.dp,vertical=10.dp),verticalArrangement=Arrangement.Center) {
            AppText(number,size=23.sp,weight=FontWeight.Bold,color=color)
            Spacer(Modifier.height(4.dp))
            AppText(label,size=13.sp,maxLines=2)
        }
    }
}

@Composable
fun ActionRow(label:String, icon:ImageVector, onClick:()->Unit, subtitle:String?=null, tint:Color=Palette.Blue) {
    SurfaceCard(onClick=onClick) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Surface(shape=RoundedCornerShape(12.dp),color=tint.copy(alpha=.1f)) {
                Icon(icon,null,Modifier.padding(9.dp).size(21.dp),tint=tint)
            }
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                AppText(label,size=15.sp,weight=FontWeight.SemiBold)
                if(subtitle!=null) AppText(subtitle,size=13.sp,color=Palette.Muted)
            }
            Icon(Icons.Outlined.ChevronRight,null,tint=Palette.Muted,modifier=Modifier.size(22.dp))
        }
    }
}

@Composable
fun AppField(label:String,value:String,onValueChange:(String)->Unit,modifier:Modifier=Modifier,keyboard:KeyboardType=KeyboardType.Text,
             singleLine:Boolean=true,placeholder:String="") {
    OutlinedTextField(
        value=value,onValueChange=onValueChange,modifier=modifier.fillMaxWidth(),
        label={AppText(label,size=13.sp,color=Palette.Muted)},
        placeholder={if(placeholder.isNotEmpty())AppText(placeholder,size=13.sp,color=Palette.Muted)},
        singleLine=singleLine, minLines=if(singleLine)1 else 3,
        keyboardOptions=KeyboardOptions(keyboardType=keyboard),
        textStyle=TextStyle(fontFamily=FontFamily.Serif,fontSize=15.sp,color=Palette.Ink),
        shape=RoundedCornerShape(13.dp),
        colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Palette.Blue,unfocusedBorderColor=Palette.Border,
            focusedContainerColor=Color.White,unfocusedContainerColor=Color.White)
    )
}

@Composable
fun PasswordField(value:String,onValueChange:(String)->Unit) {
    OutlinedTextField(value=value,onValueChange=onValueChange,modifier=Modifier.fillMaxWidth(),
        label={AppText("Mật khẩu",size=13.sp,color=Palette.Muted)},
        visualTransformation=PasswordVisualTransformation(),singleLine=true,
        textStyle=TextStyle(fontFamily=FontFamily.Serif,fontSize=15.sp,color=Palette.Ink),
        shape=RoundedCornerShape(13.dp),
        colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Palette.Blue,unfocusedBorderColor=Palette.Border,
            focusedContainerColor=Color.White,unfocusedContainerColor=Color.White))
}

@Composable
fun ChoicePill(text:String, selected:Boolean, onClick:()->Unit, color:Color=Palette.Blue) {
    Surface(modifier=Modifier.clickable(onClick=onClick),shape=RoundedCornerShape(50),
        color=if(selected)color else color.copy(alpha=.09f)) {
        AppText(text, modifier=Modifier.padding(horizontal=12.dp,vertical=10.dp),size=13.sp,
            color=if(selected)Color.White else color,weight=FontWeight.SemiBold,align=TextAlign.Center)
    }
}

@Composable
fun LabeledSwitch(label:String,checked:Boolean,onChecked:(Boolean)->Unit,subtitle:String?=null) {
    Row(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            AppText(label,size=15.sp,weight=FontWeight.SemiBold)
            if(subtitle!=null)AppText(subtitle,size=13.sp,color=Palette.Muted)
        }
        Switch(checked=checked,onCheckedChange=onChecked,colors=SwitchDefaults.colors(checkedTrackColor=Palette.Blue))
    }
}

@Composable
fun ProgressBar(progress:Float, color:Color=Palette.Blue, modifier:Modifier=Modifier) {
    LinearProgressIndicator(progress={progress.coerceIn(0f,1f)},modifier=modifier.fillMaxWidth().height(9.dp),
        color=color,trackColor=Palette.Border,strokeCap=androidx.compose.ui.graphics.StrokeCap.Round)
}

@Composable
fun TinyBadge(label:String,color:Color) {
    Surface(color=color.copy(alpha=.11f),shape=RoundedCornerShape(50)) {
        AppText(label,Modifier.padding(horizontal=10.dp,vertical=5.dp),size=13.sp,color=color,weight=FontWeight.SemiBold)
    }
}

@Composable
fun SubjectCard(subject:Subject, state:AppData, onOpen:()->Unit) {
    val value=state.progress(subject.id)
    val badgeColor=when(subject.id % 3) {0->Palette.LightAmber;1->Palette.LightGreen;else->Palette.LightBlue}
    SurfaceCard(tint=if(subject.id % 2==0) Palette.LightGreen else Color.White,onClick=onOpen) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Surface(shape=RoundedCornerShape(13.dp),color=badgeColor) {
                AppText(subject.code.take(2),Modifier.padding(12.dp),color=Palette.Teal,weight=FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                AppText(subject.title,size=15.sp,weight=FontWeight.Bold)
                AppText("Giảng viên: ${subject.lecturer}",size=13.sp,color=Palette.Muted)
                AppText("${state.subjectTasks(subject.id).size} công việc",size=13.sp,color=Palette.Teal)
            }
            AppText("${(value*100).toInt()}%",color=Palette.Teal,weight=FontWeight.SemiBold)
        }
        ProgressBar(value,Palette.Teal)
    }
}

@Composable
fun TaskCard(task:StudyTask,state:AppData,onOpen:()->Unit) {
    val color=when(task.priority){"Cao"->Palette.Red;"Vừa"->Palette.Amber;else->Palette.Green}
    val background=if(task.status=="Hoàn thành") Palette.LightGreen else when(task.priority) {
        "Cao" -> Palette.LightRed; "Vừa" -> Palette.LightBlue; else -> Color.White
    }
    SurfaceCard(tint=background,onClick=onOpen) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Surface(Modifier.width(4.dp).height(50.dp),shape=RoundedCornerShape(3.dp),color=color) {}
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                AppText(task.title,size=15.sp,weight=FontWeight.SemiBold)
                AppText(state.subjects.firstOrNull{it.id==task.subjectId}?.title ?: "Môn học",color=Palette.Muted,size=13.sp)
                AppText("Hạn: ${formatDate(task.deadline)} · ${task.progress}%",color=Palette.Muted,size=13.sp)
            }
            Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                TinyBadge(task.priority,color)
                if(task.status=="Hoàn thành") Icon(Icons.Outlined.CheckCircle,null,tint=Palette.Green,modifier=Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun BottomNav(isAdmin:Boolean,active:Int,onClick:(Int)->Unit) {
    val items=if(isAdmin) listOf(
        Triple(40,"Tổng quan",Icons.Outlined.BarChart),Triple(41,"Người dùng",Icons.Outlined.People),
        Triple(43,"Thông báo",Icons.Outlined.NotificationsNone),Triple(44,"Cài đặt",Icons.Outlined.Settings))
    else listOf(
        Triple(2,"Trang chủ",Icons.Outlined.Home),Triple(3,"Môn học",Icons.Outlined.MenuBook),
        Triple(18,"Công việc",Icons.Outlined.Checklist),Triple(25,"Thống kê",Icons.Outlined.BarChart),
        Triple(27,"Thông báo",Icons.Outlined.NotificationsNone),Triple(29,"Cài đặt",Icons.Outlined.Settings))
    // Một thanh tab duy nhất: 58dp cho nội dung + vùng cử chỉ hệ thống thực tế.
    // Không dùng margin/padding đáy đoán trước, không hiển thị khoảng trắng thừa.
    Surface(modifier=Modifier.fillMaxWidth(),color=Color.White,shadowElevation=7.dp) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness=1.dp,color=Palette.Border)
            Row(Modifier.fillMaxWidth().height(58.dp).padding(horizontal=2.dp),
                verticalAlignment=Alignment.CenterVertically) {
                items.forEach { (route,label,icon) ->
                    val selected=route==active
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .clickable { if(!selected)onClick(route) }
                            .padding(top=4.dp,bottom=3.dp),
                        horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.Center
                    ) {
                        Box(Modifier.width(39.dp).height(29.dp)
                            .background(if(selected) Palette.LightBlue else Color.Transparent, RoundedCornerShape(12.dp)),
                            contentAlignment=Alignment.Center) {
                            Icon(icon,contentDescription=label,
                                modifier=Modifier.size(20.dp),
                                tint=if(selected)Palette.Blue else Palette.Muted)
                        }
                        Spacer(Modifier.height(3.dp))
                        AppText(label,modifier=Modifier.fillMaxWidth(),size=13.sp,
                            color=if(selected)Palette.Blue else Palette.Muted,
                            weight=if(selected)FontWeight.SemiBold else FontWeight.Normal,
                            maxLines=1,align=TextAlign.Center)
                    }
                }
            }
            // Vùng điều hướng hệ thống có cùng màu với thanh tab; tránh một mảng trắng tách biệt.
            Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}
