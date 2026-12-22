package com.nhom16.studyflow

import android.app.DatePickerDialog
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter

@Composable
fun LoginScreen(s:AppData,go:(Int)->Unit) {
    var role by remember { mutableStateOf("Sinh viên") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var server by remember { mutableStateOf("10.0.2.2:1433") }
    var sqlUser by remember { mutableStateOf("") }
    var sqlPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(horizontal=22.dp,vertical=16.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(19.dp)) {
        Spacer(Modifier.height(12.dp))
        Surface(shape=RoundedCornerShape(100),color=Palette.LightBlue,modifier=Modifier.size(116.dp)) {
            Box(contentAlignment=Alignment.Center) {
                Icon(Icons.Outlined.MenuBook,null,Modifier.size(66.dp),tint=Palette.Blue)
            }
        }
        AppText("Chào mừng bạn!",size=26.sp,weight=FontWeight.Bold,align=TextAlign.Center)
        AppText("Đăng nhập để quản lý công việc học tập",color=Palette.Muted,size=14.sp,align=TextAlign.Center)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            listOf("Sinh viên","Admin").forEach { choice ->
                Box(Modifier.weight(1f)) { SoftButton(choice,{role=choice},Modifier.fillMaxWidth(),if(role==choice)Palette.Blue else Palette.Muted) }
            }
        }
        AppField("Email",email,{email=it},keyboard=KeyboardType.Email,placeholder="Email minh họa")
        PasswordField(password,{password=it})
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Checkbox(checked=rememberMe,onCheckedChange={rememberMe=it})
            AppText("Lưu đăng nhập",size=14.sp)
        }
        if (role == "Sinh viên") {
            AppField("SQL Server:cổng",server,{server=it})
            AppField("Tài khoản SQL",sqlUser,{sqlUser=it})
            PasswordField(sqlPassword,{sqlPassword=it})
        }
        if (error.isNotBlank()) AppText(error)
        AppButton(if(busy) "Đang kết nối..." else "Đăng nhập",onClick={
            if(role=="Admin") { s.endSqlSession(); s.loggedRole=role; go(40) }
            else {
                busy=true; error=""
                scope.launch {
                    try {
                        val data=DatabaseRepository.sync(server,sqlUser,sqlPassword)
                        s.acceptSql(data)
                        s.sqlSession=Triple(server,sqlUser,sqlPassword)
                        s.loggedRole="Sinh viên"; go(2)
                    } catch(e:kotlinx.coroutines.CancellationException) { throw e }
                    catch(e:Exception) { error=e.message ?: "Không kết nối được SQL" }
                    finally { busy=false }
                }
            }
        },modifier=Modifier.fillMaxWidth(),enabled=!busy && (role=="Admin" || (sqlUser.isNotBlank() && sqlPassword.isNotBlank())))
        SurfaceCard(tint=Palette.LightBlue) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Shield,null,tint=Palette.Blue)
                Column {
                    AppText("Chế độ trình diễn",weight=FontWeight.Bold)
                    AppText("Sinh viên dùng SQL Server cho tài khoản demo 1; Admin lưu cục bộ. Email và mật khẩu ứng dụng chưa được xác thực.",size=13.sp)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(s:AppData,go:(Int)->Unit) {
    val pending=s.tasks.filter {it.status!="Hoàn thành"}.sortedBy{it.deadline}
    AppText("Xin chào, sinh viên!",size=21.sp,weight=FontWeight.Bold)
    // Banner toàn chiều ngang theo Figma: màu xanh đậm + vòng tròn trang trí.
    Surface(Modifier.fillMaxWidth().heightIn(min=155.dp).clickable { go(18) },
        color=Palette.Blue,shape=RoundedCornerShape(18.dp)) {
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.align(Alignment.TopEnd).offset(x=42.dp,y=(-22).dp)
                .size(140.dp).background(Color(0xFF3A84FF).copy(alpha=.70f),RoundedCornerShape(100)))
            Box(Modifier.align(Alignment.BottomEnd).offset(x=28.dp,y=32.dp)
                .size(84.dp).background(Color(0xFF6DA6FF).copy(alpha=.38f),RoundedCornerShape(100)))
            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                AppText("KẾ HOẠCH CỦA BẠN",size=13.sp,color=Color.White,weight=FontWeight.SemiBold)
                AppText("Bắt đầu ngày mới\nthật hiệu quả ✦",size=23.sp,color=Color.White,weight=FontWeight.Bold)
                Surface(shape=RoundedCornerShape(50),color=Color.White,
                    modifier=Modifier.clickable { go(18) }) {
                    AppText("Xem lịch học  →",Modifier.padding(horizontal=19.dp,vertical=8.dp),
                        color=Palette.Blue,weight=FontWeight.SemiBold,size=13.sp)
                }
            }
        }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Metric("${s.tasks.size}","Tổng công việc",Palette.Blue,Modifier.weight(1f))
        Metric("${s.completedCount()}","Đã hoàn thành",Palette.Green,Modifier.weight(1f))
        Metric("${pending.size}","Cần ưu tiên",Palette.Red,Modifier.weight(1f))
    }
    SectionTitle("Sắp đến hạn","Xem tất cả") { go(18) }
    pending.take(3).forEach { task -> TaskCard(task,s) {s.currentTaskId=task.id;go(20)} }
    SectionTitle("Tiến độ trong tuần","Chi tiết") {go(26)}
    SurfaceCard {
        val value=if(s.tasks.isEmpty())0f else s.completedCount().toFloat()/s.tasks.size
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            AppText("Đã hoàn thành ${s.completedCount()}/${s.tasks.size} công việc",size=14.sp)
            AppText("${(value*100).toInt()}%",color=Palette.Blue,weight=FontWeight.Bold)
        }
        ProgressBar(value)
    }
    SurfaceCard(tint=Palette.LightGreen,onClick={go(23)}) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.TrackChanges,null,tint=Palette.Teal,modifier=Modifier.size(22.dp))
            AppText("Giữ nhịp độ! Xem Radar để cân bằng tuần học.",color=Palette.Teal,size=14.sp,
                weight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight,null,tint=Palette.Teal,modifier=Modifier.size(20.dp))
        }
    }
}

@Composable
fun SubjectListScreen(s:AppData,go:(Int)->Unit) {
    var query by remember { mutableStateOf("") }
    AppField("Tìm kiếm môn học",query,{query=it})
    SoftButton("Tìm kiếm",{s.searchQuery=query;s.subjectSearch=true;go(46)},Modifier.fillMaxWidth())
    SoftButton("Danh mục 59 môn học",{go(47)},Modifier.fillMaxWidth())
    SurfaceCard(tint=Palette.LightGreen) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.MenuBook,null,tint=Palette.Teal,modifier=Modifier.size(26.dp))
            Column(Modifier.weight(1f)) {
                AppText("Hành trình học tập của bạn",size=16.sp,color=Palette.Teal,weight=FontWeight.Bold)
                AppText("Theo dõi môn học và tiến độ mỗi ngày",size=13.sp,color=Palette.Ink)
            }
        }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
        Metric("${s.subjects.size}","Môn học",Palette.Teal,Modifier.weight(1f))
        Metric("${s.tasks.size}","Công việc",Palette.Teal,Modifier.weight(1f))
        Metric("${if(s.tasks.isEmpty())0 else s.completedCount()*100/s.tasks.size}%","Hoàn thành",Palette.Teal,Modifier.weight(1f))
    }
    SectionTitle("Danh sách môn học","Thêm mới") {s.currentSubjectId=0;go(4)}
    s.subjects.filter{it.title.contains(query,true)||it.code.contains(query,true)}.forEach{ item ->
        SubjectCard(item,s){s.currentSubjectId=item.id;go(5)}
    }
    SurfaceCard(tint=Palette.LightGreen) {AppText("Mẹo: Gắn môn học để theo dõi từng deadline và đánh giá giảng viên.",color=Palette.Teal)}
}

@Composable
fun SubjectFormScreen(s:AppData,go:(Int)->Unit) {
    val editing=s.currentSubjectId!=0 && s.subjects.any {it.id==s.currentSubjectId}
    val original=s.subjects.firstOrNull {it.id==s.currentSubjectId}
    var code by remember(s.currentSubjectId) {mutableStateOf(original?.code ?: "")}
    var name by remember(s.currentSubjectId) {mutableStateOf(original?.title ?: "")}
    var lecturer by remember(s.currentSubjectId) {mutableStateOf(original?.lecturer ?: "")}
    var note by remember(s.currentSubjectId) {mutableStateOf(original?.note ?: "")}
    SurfaceCard(tint=Palette.LightGreen) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.MenuBook,null,tint=Palette.Teal)
            Column { AppText("Thông tin môn học",weight=FontWeight.Bold,color=Palette.Teal)
                AppText("Các trường đánh dấu * là bắt buộc",size=13.sp,color=Palette.Muted) }
        }
    }
    AppField("Mã môn học *",code,{code=it})
    AppField("Tên môn học *",name,{name=it})
    AppField("Giảng viên",lecturer,{lecturer=it})
    AppField("Ghi chú",note,{note=it},singleLine=false)
    SurfaceCard(tint=Palette.LightGreen) {AppText("Môn học sẽ xuất hiện trong danh sách sau khi lưu.",color=Palette.Teal)}
    AppButton("Lưu môn học",onClick={
        s.saveSubject(code.trim(),name.trim(),lecturer.trim(),note.trim(),editing);go(5)
    },enabled=code.isNotBlank() && name.isNotBlank(),modifier=Modifier.fillMaxWidth(),accent=Palette.Blue)
}

@Composable
fun SubjectDetailScreen(s:AppData,go:(Int)->Unit) {
    val subject=s.subject(); val subjectTasks=s.subjectTasks(subject.id)
    var tab by remember {mutableStateOf("Công việc")}
    SurfaceCard(tint=Palette.LightAmber) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.MenuBook,null,Modifier.size(36.dp),tint=Palette.Amber)
            Column {
                AppText(subject.title,size=19.sp,weight=FontWeight.Bold)
                AppText("Giảng viên: ${subject.lecturer}",color=Palette.Muted)
                AppText("Mã môn: ${subject.code}",color=Palette.Muted,size=13.sp)
            }
        }
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        AppText("Tiến độ môn học",weight=FontWeight.Bold,size=16.sp)
        AppText("${(s.progress(subject.id)*100).toInt()}%",color=Palette.Amber,weight=FontWeight.Bold)
    }
    ProgressBar(s.progress(subject.id),Palette.Amber)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Metric("${subjectTasks.size}","Tổng việc",Palette.Amber,Modifier.weight(1f))
        Metric("${subjectTasks.count{it.status=="Hoàn thành"}}","Đã xong",Palette.Green,Modifier.weight(1f))
        Metric("${subjectTasks.count{it.status!="Hoàn thành"}}","Chưa xong",Palette.Red,Modifier.weight(1f))
    }
    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f)){SoftButton("Công việc (${subjectTasks.size})",{tab="Công việc"},Modifier.fillMaxWidth(),Palette.Amber)}
        Box(Modifier.weight(1f)){SoftButton("Thông tin môn",{tab="Thông tin"},Modifier.fillMaxWidth(),Palette.Teal)}
    }
    if(tab=="Công việc") {
        subjectTasks.forEach { TaskCard(it,s){s.currentTaskId=it.id;go(20)} }
        AppButton("+ Thêm công việc",onClick={s.currentTaskId=0;go(19)},modifier=Modifier.fillMaxWidth())
    } else SurfaceCard { AppText("Mô tả: ${subject.note}"); AppText("Giảng viên: ${subject.lecturer}") }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AppButton("ĐG môn học",{
            s.ratingKind="Môn học";s.ratingStars=5;s.ratingTags.clear();go(10)
        },Modifier.fillMaxWidth(),Palette.Teal) }
        Box(Modifier.weight(1f)) { AppButton("ĐG giảng viên",{
            s.ratingKind="Giảng viên";s.ratingStars=5;s.ratingTags.clear();go(15)
        },Modifier.fillMaxWidth(),Palette.Purple) }
    }
    SoftButton("Xem tổng hợp đánh giá",{go(17)},Modifier.fillMaxWidth(),Palette.Amber)
    SoftButton("Chỉnh sửa môn học",{go(4)},Modifier.fillMaxWidth())
}

@Composable
fun TaskListScreen(s:AppData,go:(Int)->Unit) {
    var search by remember {mutableStateOf(s.searchQuery)}
    var selectedDate by remember {mutableStateOf(LocalDate.now().toString())}
    AppField("Tìm công việc hoặc môn học",search,{search=it;s.searchQuery=it;s.subjectSearch=false})
    SoftButton("Xem kết quả tìm kiếm",{s.searchQuery=search;s.subjectSearch=false;go(46)},Modifier.fillMaxWidth())
    SectionTitle("Lịch / Deadline","Xem lịch đầy đủ") {go(21)}
    WeekStrip(selectedDate,{selectedDate=it})
    val due=s.tasks.filter{it.deadline==selectedDate && it.status!="Hoàn thành"}
    SurfaceCard(tint=Palette.LightAmber,onClick={go(21)}) {
        AppText("${s.displayDate(selectedDate)} · ${due.size} công việc cần chú ý",color=Palette.Amber,weight=FontWeight.Bold)
        if(due.isEmpty())AppText("Không có deadline vào ngày này.",color=Palette.Muted)
        else due.take(2).forEach {AppText("• ${it.title}",size=13.sp)}
    }
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Tất cả","Chưa hoàn thành","Hoàn thành").forEach { key ->
            ChoicePill(if(key=="Chưa hoàn thành")"Chưa xong" else key,key==s.filterStatus,{s.filterStatus=key},Palette.Blue)
        }
    }
    SectionTitle("Danh sách công việc","Lọc") {s.subjectSearch=false;go(22)}
    val sorted=if(s.sortMode=="Ưu tiên cao") s.tasks.sortedBy {when(it.priority){"Cao"->0;"Vừa"->1;else->2}}
    else if(s.sortMode=="Mới tạo") s.tasks.sortedByDescending {it.id}
    else s.tasks.sortedBy {it.deadline}
    sorted.filter { task ->
        (s.filterStatus=="Tất cả" || task.status==s.filterStatus || (s.filterStatus=="Chưa hoàn thành"&&task.status!="Hoàn thành")) &&
        (s.filterPriority=="Tất cả" || task.priority==s.filterPriority) &&
        (s.filterSubject==0 || task.subjectId==s.filterSubject) &&
        (task.title.contains(search,true) || s.subjects.firstOrNull{it.id==task.subjectId}?.title?.contains(search,true)==true)
    }.forEach{TaskCard(it,s){s.currentTaskId=it.id;go(20)}}
    AppButton("+ Thêm công việc",onClick={s.currentTaskId=0;go(19)},modifier=Modifier.fillMaxWidth())
    ActionRow("Radar tải học tập",Icons.Outlined.AutoGraph,{go(23)},"Xem phân bổ tải học tập trong tuần",Palette.Purple)
}

@Composable
fun WeekStrip(selected:String,onSelect:(String)->Unit) {
    val now=LocalDate.now();val monday=now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val labels=listOf("T2","T3","T4","T5","T6","T7","CN")
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
        (0L..6L).forEach { i ->
            val d=monday.plusDays(i);val iso=d.toString();val chosen=selected==iso
            Surface(Modifier.weight(1f).clickable {onSelect(iso)},shape=RoundedCornerShape(12.dp),
                color=if(chosen)Palette.Blue else Color.White) {
                Column(Modifier.padding(vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    AppText(labels[i.toInt()],size=13.sp,color=if(chosen)Color.White else Palette.Muted)
                    AppText("${d.dayOfMonth}",size=16.sp,color=if(chosen)Color.White else Palette.Ink,weight=FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DateField(value:String,onChange:(String)->Unit) {
    val context= LocalContext.current
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) {AppField("Hạn hoàn thành (yyyy-MM-dd)",value,onChange)}
        IconButton(onClick={
            val d=runCatching{LocalDate.parse(value)}.getOrDefault(LocalDate.now())
            DatePickerDialog(context,{_,year,month,day->onChange(LocalDate.of(year,month+1,day).toString())},
                d.year,d.monthValue-1,d.dayOfMonth).show()
        }){Icon(Icons.Outlined.CalendarMonth,"Chọn ngày",tint=Palette.Blue)}
    }
}

@Composable
fun TaskFormScreen(s:AppData,go:(Int)->Unit) {
    val editing=s.currentTaskId!=0 && s.tasks.any{it.id==s.currentTaskId}
    val original=s.tasks.firstOrNull{it.id==s.currentTaskId}
    var name by remember(s.currentTaskId){mutableStateOf(original?.title ?: "")}
    var note by remember(s.currentTaskId){mutableStateOf(original?.description ?: "")}
    var deadline by remember(s.currentTaskId){mutableStateOf(original?.deadline ?: dateAfter(2))}
    var subjectId by remember(s.currentTaskId){mutableIntStateOf(original?.subjectId ?: (s.subjects.firstOrNull{it.id==s.currentSubjectId}?.id ?: s.subjects.firstOrNull()?.id ?: 1))}
    var priority by remember(s.currentTaskId){mutableStateOf(original?.priority ?: "Vừa")}
    var status by remember(s.currentTaskId){mutableStateOf(original?.status ?: "Chưa hoàn thành")}
    var hours by remember(s.currentTaskId){mutableStateOf("${original?.hours ?: 2}")}
    VoiceInput(autoStart = s.widgetVoice, onStarted = { s.widgetVoice = false }) { spoken -> name=spoken }
    AppField("Tên công việc *",name,{name=it})
    SectionTitle("Môn học")
    s.subjects.forEach { sub -> ChoicePill(sub.title,subjectId==sub.id,{subjectId=sub.id},Palette.Teal) }
    AppField("Mô tả",note,{note=it},singleLine=false)
    DateField(deadline,{deadline=it})
    SectionTitle("Mức độ ưu tiên")
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Thấp","Vừa","Cao").forEach{ChoicePill(it,it==priority,{priority=it},if(it=="Cao")Palette.Red else Palette.Amber)}
    }
    SectionTitle("Trạng thái")
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Chưa hoàn thành","Đang thực hiện","Hoàn thành").forEach {key ->
            ChoicePill(key,key==status,{status=key})
        }
    }
    AppField("Số giờ ước tính",hours,{hours=it.filter(Char::isDigit)},keyboard=KeyboardType.Number)
    AppButton("Lưu công việc",onClick={
        s.saveTask(name.trim(),subjectId,deadline,priority,status,note,hours.toIntOrNull()?.coerceAtLeast(1)?:1,editing);go(20)
    },enabled=name.isNotBlank() && runCatching{LocalDate.parse(deadline)}.isSuccess,modifier=Modifier.fillMaxWidth())
}

@Composable
fun TaskDetailScreen(s:AppData,go:(Int)->Unit) {
    val task=s.task(); val related=s.subjects.firstOrNull{it.id==task.subjectId}
    SurfaceCard(tint=Palette.LightBlue) {
        AppText(task.title,size=21.sp,weight=FontWeight.Bold)
        TinyBadge(task.status,if(task.status=="Hoàn thành")Palette.Green else Palette.Blue)
    }
    SurfaceCard {
        listOf("Môn học" to (related?.title?:""), "Deadline" to s.displayDate(task.deadline),
            "Mức ưu tiên" to task.priority,"Trạng thái" to task.status,"Thời gian ước tính" to "${task.hours} giờ").forEach{(key,value)->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                AppText(key,modifier=Modifier.weight(.4f),color=Palette.Muted)
                AppText(value,modifier=Modifier.weight(.6f),weight=FontWeight.SemiBold,align=TextAlign.End)
            }
            HorizontalDivider(color=Palette.Border)
        }
    }
    ProgressEditor(task,s)
    SectionTitle("Mô tả")
    SurfaceCard {AppText(task.description.ifBlank {"Không có mô tả"})}
    Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f)) { SoftButton("Chỉnh sửa",{go(19)},Modifier.fillMaxWidth()) }
        Box(Modifier.weight(1f)) { AppButton(if(task.status=="Hoàn thành")"Làm lại" else "✓ Hoàn thành",{
            s.updateTask(task.id){it.copy(status=if(it.status=="Hoàn thành")"Đang thực hiện" else "Hoàn thành")}
        },Modifier.fillMaxWidth(),Palette.Green) }
    }
    SoftButton("Xem trong lịch",{go(21)},Modifier.fillMaxWidth(),Palette.Amber)
}

@Composable
fun CalendarScreen(s:AppData,go:(Int)->Unit) {
    var offset by remember {mutableIntStateOf(0)}
    var selectedDate by remember {mutableStateOf(LocalDate.now().toString())}
    val month=YearMonth.now().plusMonths(offset.toLong())
    SurfaceCard {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            IconButton(onClick={offset--}){Icon(Icons.Outlined.ChevronLeft,"Tháng trước")}
            AppText("Tháng ${month.monthValue}/${month.year}",weight=FontWeight.Bold,size=18.sp)
            IconButton(onClick={offset++}){Icon(Icons.Outlined.ChevronRight,"Tháng sau")}
        }
        val labels=listOf("T2","T3","T4","T5","T6","T7","CN")
        Row(Modifier.fillMaxWidth()) { labels.forEach{Box(Modifier.weight(1f),contentAlignment=Alignment.Center){AppText(it,color=Palette.Muted,size=13.sp)}} }
        val leading=month.atDay(1).dayOfWeek.value-1
        val count=month.lengthOfMonth()
        val rows=(leading+count+6)/7
        for(row in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for(col in 0..6) {
                    val day=row*7+col-leading+1
                    if(day !in 1..count) Spacer(Modifier.weight(1f).height(44.dp))
                    else {
                        val iso=month.atDay(day).toString()
                        val selected=selectedDate==iso
                        val has=s.tasks.any{it.deadline==iso}
                        Box(Modifier.weight(1f).height(44.dp).clickable {selectedDate=iso},contentAlignment=Alignment.Center) {
                            Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                Surface(shape=RoundedCornerShape(50),color=if(selected)Palette.Blue else Color.Transparent) {
                                    AppText("$day",Modifier.padding(horizontal=8.dp,vertical=4.dp),color=if(selected)Color.White else Palette.Ink)
                                }
                                if(has)Box(Modifier.size(5.dp).background(Palette.Red,RoundedCornerShape(50)))
                            }
                        }
                    }
                }
            }
        }
    }
    SectionTitle("Công việc ngày ${s.displayDate(selectedDate)}")
    val dayTasks=s.tasks.filter{it.deadline==selectedDate}
    if(dayTasks.isEmpty())SurfaceCard{AppText("Không có công việc vào ngày này.",color=Palette.Muted)}
    else dayTasks.forEach{TaskCard(it,s){s.currentTaskId=it.id;go(20)}}
    AppButton("+ Thêm deadline",{s.currentTaskId=0;go(19)},Modifier.fillMaxWidth())
}

@Composable
fun FilterScreen(s:AppData,go:(Int)->Unit) {
    SurfaceCard(tint=Palette.LightBlue) {AppText("Bộ lọc công việc",weight=FontWeight.Bold,color=Palette.Blue);AppText("Chọn điều kiện phù hợp")}
    SectionTitle("Trạng thái")
    listOf("Tất cả","Chưa hoàn thành","Đang thực hiện","Hoàn thành").forEach {ChoicePill(it,it==s.filterStatus,{s.filterStatus=it})}
    SectionTitle("Độ ưu tiên")
    FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Tất cả","Thấp","Vừa","Cao").forEach{ChoicePill(it,it==s.filterPriority,{s.filterPriority=it},Palette.Amber)}
    }
    SectionTitle("Môn học")
    ChoicePill("Tất cả",s.filterSubject==0,{s.filterSubject=0})
    s.subjects.forEach { sub -> ChoicePill(sub.title,s.filterSubject==sub.id,{s.filterSubject=sub.id}) }
    SectionTitle("Sắp xếp theo")
    listOf("Deadline gần nhất","Ưu tiên cao","Mới tạo").forEach {ChoicePill(it,it==s.sortMode,{s.sortMode=it},Palette.Purple)}
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)){SoftButton("Xóa bộ lọc",{s.filterStatus="Tất cả";s.filterPriority="Tất cả";s.sortMode="Deadline gần nhất";s.filterSubject=0;s.searchQuery=""},Modifier.fillMaxWidth())}
        Box(Modifier.weight(1f)){AppButton("Áp dụng",{s.subjectSearch=false;go(46)},Modifier.fillMaxWidth())}
    }
}

@Composable
fun RadarScreen(s:AppData,go:(Int)->Unit) {
    val begin=LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val dates=(0L..6L).map{begin.plusDays(it)}
    val workload=dates.map {date -> s.tasks.filter{it.deadline==date.toString() && it.status!="Hoàn thành"}.sumOf{it.hours} }
    val peak=workload.maxOrNull() ?:0
    SurfaceCard(tint=Palette.LightPurple) {
        AppText("Radar tải học tập",size=20.sp,weight=FontWeight.Bold,color=Palette.Purple)
        AppText("Đo số giờ công việc theo deadline trong 7 ngày; ngày cao điểm sẽ được đánh dấu.")
    }
    SurfaceCard {
        SectionTitle("Tải học tập theo ngày")
        Row(Modifier.fillMaxWidth().height(180.dp),verticalAlignment=Alignment.Bottom,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            workload.forEachIndexed {i,value->
                Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Bottom) {
                    AppText("${value}h",color=if(value>=5)Palette.Red else Palette.Purple,size=13.sp)
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.fillMaxWidth().height((12+value*20).coerceAtMost(130).dp)
                        .background(if(value>=5)Palette.Red else Palette.Purple.copy(alpha=.45f),RoundedCornerShape(topStart=8.dp,topEnd=8.dp)))
                    AppText("T${i+2}",color=Palette.Muted,size=13.sp)
                }
            }
        }
    }
    SurfaceCard(tint=if(peak>=5)Palette.LightRed else Palette.LightGreen) {
        AppText(if(peak>=5)"Có ngày tải cao: $peak giờ" else "Tải học tập tương đối cân bằng: tối đa $peak giờ",weight=FontWeight.Bold,
            color=if(peak>=5)Palette.Red else Palette.Teal)
        AppText("Đây là ước tính theo thời lượng bạn đã nhập, không phải dự đoán AI.")
    }
    AppButton("Xem gợi ý giảm tải",{go(24)},Modifier.fillMaxWidth(),Palette.Purple)
    ActionRow("Xem lịch và deadline",Icons.Outlined.CalendarMonth,{go(21)})
}

@Composable
fun SuggestionsScreen(s:AppData,go:(Int)->Unit) {
    AppText("Gợi ý giảm tải từ lịch học",weight=FontWeight.Bold,size=17.sp)
    SurfaceCard(tint=Palette.LightPurple) {AppText("Có thể chuyển thời gian tự học sang ngày nhẹ hơn nếu deadline cho phép. Phần gợi ý không tự thay đổi hạn nộp của giảng viên.",color=Palette.Purple)}
    val todo=s.tasks.filter{it.status!="Hoàn thành"}.sortedByDescending{it.hours}
    todo.take(5).forEach { task ->
        SurfaceCard {
            AppText(task.title,weight=FontWeight.Bold)
            AppText("Ước tính ${task.hours} giờ · Deadline ${s.displayDate(task.deadline)}",color=Palette.Muted)
            SoftButton("Xem công việc và điều chỉnh",{s.currentTaskId=task.id;go(20)},Modifier.fillMaxWidth(),Palette.Purple)
        }
    }
    AppButton("Trở lại Radar",{go(23)},Modifier.fillMaxWidth())
}

@Composable
fun StatisticsScreen(s:AppData,go:(Int)->Unit) {
    val pct=if(s.tasks.isEmpty())0f else s.completedCount().toFloat()/s.tasks.size
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Metric("${s.tasks.size}","Tổng việc",Palette.Blue,Modifier.weight(1f))
        Metric("${s.completedCount()}","Hoàn thành",Palette.Green,Modifier.weight(1f))
        Metric("${s.tasks.count{it.deadline<dateAfter(0)&&it.status!="Hoàn thành"}}","Quá hạn",Palette.Red,Modifier.weight(1f))
    }
    SectionTitle("Tiến độ tổng quan","Theo tuần") {go(26)}
    SurfaceCard {
        AppText("${(pct*100).toInt()}%",size=31.sp,weight=FontWeight.Bold,color=Palette.Blue)
        AppText("${s.completedCount()}/${s.tasks.size} công việc đã hoàn thành",color=Palette.Muted)
        ProgressBar(pct)
    }
    SectionTitle("Tiến độ theo môn học")
    s.subjects.forEach {sub ->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            AppText(sub.title,modifier=Modifier.weight(1f))
            AppText("${(s.progress(sub.id)*100).toInt()}%",weight=FontWeight.Bold,color=Palette.Teal)
        }
        ProgressBar(s.progress(sub.id),Palette.Teal)
    }
    SectionTitle("Thống kê học tập")
    ActionRow("Radar tải học tập",Icons.Outlined.AutoGraph,{go(23)})
    ActionRow("Tiến độ tuần",Icons.Outlined.BarChart,{go(26)})
}

@Composable
fun WeeklyScreen(s:AppData,go:(Int)->Unit) {
    var shift by remember {mutableIntStateOf(0)}
    val start=LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(shift.toLong())
    val end=start.plusDays(6)
    val weekTasks=s.tasks.filter {runCatching{LocalDate.parse(it.deadline)}.getOrNull()?.let{d-> !d.isBefore(start)&&!d.isAfter(end)}==true}
    SurfaceCard {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            IconButton(onClick={shift--}){Icon(Icons.Outlined.ChevronLeft,"Tuần trước")}
            AppText("${s.displayDate(start.toString())} – ${s.displayDate(end.toString())}",
                modifier=Modifier.weight(1f),weight=FontWeight.Bold,size=14.sp,align=TextAlign.Center,maxLines=2)
            IconButton(onClick={shift++}){Icon(Icons.Outlined.ChevronRight,"Tuần sau")}
        }
        val progress=if(weekTasks.isEmpty())0f else weekTasks.count{it.status=="Hoàn thành"}.toFloat()/weekTasks.size
        AppText("${(progress*100).toInt()}% hoàn thành",weight=FontWeight.Bold,color=Palette.Blue,size=22.sp)
        ProgressBar(progress)
    }
    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
        Metric("${weekTasks.size}","Tổng việc",Palette.Blue,Modifier.weight(1f))
        Metric("${weekTasks.count{it.status=="Hoàn thành"}}","Đã xong",Palette.Green,Modifier.weight(1f))
        Metric("${weekTasks.count{it.status!="Hoàn thành"}}","Còn lại",Palette.Red,Modifier.weight(1f))
    }
    SectionTitle("Công việc trong tuần")
    if(weekTasks.isEmpty())SurfaceCard{AppText("Không có công việc trong tuần này.",color=Palette.Muted)}
    weekTasks.forEach{TaskCard(it,s){s.currentTaskId=it.id;go(20)}}
}

@Composable
fun NotificationsScreen(s:AppData,go:(Int)->Unit) {
    var unreadOnly by remember {mutableStateOf(false)}
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        ChoicePill("Tất cả (${s.notices.size})",!unreadOnly,{unreadOnly=false})
        ChoicePill("Chưa đọc (${s.notices.count{!it.read}})",unreadOnly,{unreadOnly=true})
    }
    SectionTitle("Trung tâm thông báo")
    s.notices.filter{!unreadOnly||!it.read}.forEach{notice->
        SurfaceCard(onClick={s.currentNoticeId=notice.id;s.readNotice(notice.id);go(28)},tint=if(!notice.read)Palette.LightBlue else Color.White) {
            Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Outlined.NotificationsNone,null,tint=Palette.Blue)
                Column(Modifier.weight(1f)){
                    AppText(notice.title,weight=FontWeight.Bold)
                    AppText(notice.message,color=Palette.Muted,size=13.sp)
                    AppText(notice.timestamp,color=Palette.Muted,size=13.sp)
                }
            }
        }
    }
    ActionRow("Cài đặt nhắc nhở",Icons.Outlined.Settings,{go(31)})
}

@Composable
fun NotificationDetailScreen(s:AppData,go:(Int)->Unit) {
    val n=s.notice()
    SurfaceCard(tint=Palette.LightBlue) {
        Icon(Icons.Outlined.NotificationsNone,null,tint=Palette.Blue)
        AppText(n.title,size=22.sp,weight=FontWeight.Bold)
        AppText(n.timestamp,color=Palette.Muted)
    }
    SurfaceCard {AppText(n.message,size=16.sp)}
    AppButton("Xem công việc liên quan",{go(18)},Modifier.fillMaxWidth())
    SoftButton("Trở về thông báo",{go(27)},Modifier.fillMaxWidth())
}
