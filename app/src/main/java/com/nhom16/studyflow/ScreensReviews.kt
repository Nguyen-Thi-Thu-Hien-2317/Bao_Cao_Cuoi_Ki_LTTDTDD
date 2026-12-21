package com.nhom16.studyflow

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RatingScreen(route:Int,s:AppData,go:(Int)->Unit) {
    val teacher=route>=11
    val stars=(route-6)%5+1
    LaunchedEffect(route) {s.ratingKind=if(teacher)"Giảng viên" else "Môn học";s.ratingStars=stars}
    val sub=s.subject()
    SurfaceCard(tint=if(teacher)Palette.LightPurple else Palette.LightGreen) {
        Icon(androidx.compose.material.icons.Icons.Outlined.School,null,tint=if(teacher)Palette.Purple else Palette.Teal)
        AppText(if(teacher)"Đánh giá ${sub.lecturer}" else "Đánh giá ${sub.title}",size=20.sp,weight=FontWeight.Bold)
        AppText("Bạn có thể chọn từ 1 đến 5 sao và thêm nhận xét. Dữ liệu lưu cục bộ trên thiết bị.",color=Palette.Muted)
    }
    SectionTitle("Mức độ hài lòng")
    SurfaceCard {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
            (1..5).forEach {value ->
                IconButton(onClick={
                    s.ratingStars=value
                    val next=(if(teacher)11 else 6)+value-1
                    if(next!=route)go(next)
                },modifier=Modifier.size(52.dp)) {
                    Icon(if(value<=stars)Icons.Filled.Star else Icons.Outlined.StarBorder,"Chọn $value sao",
                        tint=if(value<=stars)Palette.Amber else Palette.Muted,modifier=Modifier.size(35.dp))
                }
            }
        }
        AppText("$stars/5 sao",Modifier.fillMaxWidth(),size=18.sp,weight=FontWeight.Bold,
            color=Palette.Amber,align=TextAlign.Center)
    }
    SectionTitle("Nhận xét nhanh")
    val choices=if(teacher) listOf("Giảng dễ hiểu","Hỗ trợ nhiệt tình","Nội dung rõ ràng","Cần cải thiện tương tác","Phản hồi nhanh")
        else listOf("Nội dung hữu ích","Bài tập thực tế","Khối lượng hợp lý","Nhiều deadline","Dễ tiếp thu")
    choices.forEach {label ->
        ChoicePill(label,s.ratingTags.contains(label),{
            if(s.ratingTags.contains(label))s.ratingTags.remove(label) else s.ratingTags.add(label)
        },if(teacher)Palette.Purple else Palette.Teal)
    }
    if(teacher) LabeledSwitch("Đánh giá ẩn danh",s.ratingAnonymous,{s.ratingAnonymous=it},"Không hiển thị tên trong bản tổng hợp")
    AppButton("Tiếp tục xác nhận",{go(16)},Modifier.fillMaxWidth(),if(teacher)Palette.Purple else Palette.Teal)
    SoftButton("Xem các đánh giá đã gửi",{go(17)},Modifier.fillMaxWidth())
}

@Composable
fun RatingConfirmScreen(s:AppData,go:(Int)->Unit) {
    SurfaceCard(tint=Palette.LightPurple) {
        Icon(Icons.Outlined.CheckCircle,null,tint=Palette.Purple,modifier=Modifier.size(36.dp))
        AppText("Xác nhận đánh giá",weight=FontWeight.Bold,size=21.sp)
        AppText("Vui lòng kiểm tra nội dung trước khi lưu trên thiết bị.")
    }
    SurfaceCard {
        AppText("Môn học: ${s.subject().title}",weight=FontWeight.SemiBold)
        AppText("Đối tượng: ${s.ratingKind}")
        AppText("Số sao: ${s.ratingStars}/5",color=Palette.Amber,weight=FontWeight.Bold)
        AppText("Nhận xét: ${s.ratingTags.joinToString().ifBlank {"Không có nhận xét"}}")
        AppText("Ẩn danh: ${if(s.ratingKind=="Giảng viên"&&s.ratingAnonymous)"Có" else "Không"}")
    }
    AppButton("Xác nhận và lưu đánh giá",{
        s.review();go(17)
    },Modifier.fillMaxWidth(),Palette.Purple)
    SoftButton("Quay lại chỉnh sửa",{go((if(s.ratingKind=="Giảng viên")11 else 6)+s.ratingStars-1)},Modifier.fillMaxWidth())
}

@Composable
fun RatingSummaryScreen(s:AppData,go:(Int)->Unit) {
    val reviews=s.ratings.filter{it.subjectId==s.currentSubjectId}
    SectionTitle("Tổng hợp đánh giá")
    SurfaceCard(tint=Palette.LightAmber) {
        AppText(s.subject().title,size=18.sp,weight=FontWeight.Bold)
        AppText("${reviews.size} lượt đánh giá đã lưu trên thiết bị")
        if(reviews.isNotEmpty()) {
            val average=reviews.map{it.stars}.average()
            AppText("${"%.1f".format(average)} / 5 sao",size=25.sp,color=Palette.Amber,weight=FontWeight.Bold)
        }
    }
    if(reviews.isEmpty()) SurfaceCard {AppText("Chưa có đánh giá. Chọn chức năng bên dưới để bắt đầu.",color=Palette.Muted)}
    reviews.reversed().forEach {review ->
        SurfaceCard {
            AppText("${review.kind} · ${review.stars} sao",size=16.sp,weight=FontWeight.Bold,color=Palette.Purple)
            AppText(review.tags.ifBlank {"Chưa chọn nhận xét"},color=Palette.Muted)
            AppText(if(review.anonymous)"Người đánh giá: Ẩn danh" else "Người đánh giá: ${s.profileName}",size=13.sp)
        }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) {SoftButton("Đánh giá môn học",{s.ratingKind="Môn học";s.ratingStars=5;go(10)},Modifier.fillMaxWidth(),Palette.Teal)}
        Box(Modifier.weight(1f)) {SoftButton("Đánh giá giảng viên",{s.ratingKind="Giảng viên";s.ratingStars=5;go(15)},Modifier.fillMaxWidth(),Palette.Purple)}
    }
    AppButton("Về chi tiết môn học",{go(5)},Modifier.fillMaxWidth())
}
