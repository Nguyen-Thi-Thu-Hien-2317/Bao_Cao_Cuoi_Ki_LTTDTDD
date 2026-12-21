package com.nhom16.studyflow

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import java.text.Normalizer
import java.time.LocalDate

private fun normalized(s:String)=Normalizer.normalize(s.lowercase(),Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").replace('đ','d')

@Composable fun SearchResultsScreen(s:AppData,go:(Int)->Unit) {
    AppField("Từ khóa",s.searchQuery,{s.searchQuery=it})
    val q=normalized(s.searchQuery.trim())
    if(s.subjectSearch){
        val items=s.subjects.filter{normalized(it.title+" "+it.code).contains(q)}
        AppText("${items.size} kết quả")
        items.forEach{SubjectCard(it,s){s.currentSubjectId=it.id;go(5)}}
    } else {
        SoftButton("Bộ lọc",{go(22)},Modifier.fillMaxWidth())
        val items=s.tasks.filter{ t ->
            normalized(t.title+" "+t.description+" "+(s.subjects.firstOrNull{it.id==t.subjectId}?.title?:"")).contains(q) &&
            (s.filterSubject==0||t.subjectId==s.filterSubject) &&
            (s.filterPriority=="Tất cả"||t.priority==s.filterPriority) &&
            (s.filterStatus=="Tất cả"||t.status==s.filterStatus||(s.filterStatus=="Chưa hoàn thành"&&t.status!="Hoàn thành"))
        }.let{ when(s.sortMode){"Ưu tiên cao"->it.sortedBy{t->when(t.priority){"Cao"->0;"Vừa"->1;else->2}};"Mới tạo"->it.sortedByDescending{t->t.id};else->it.sortedBy{t->t.deadline}} }
        AppText("${items.size} kết quả")
        if(items.isEmpty()) AppText("Không tìm thấy công việc phù hợp")
        items.forEach{TaskCard(it,s){s.currentTaskId=it.id;go(20)}}
    }
}

@Composable fun SubjectCatalogScreen(s:AppData,go:(Int)->Unit){
    val context=LocalContext.current
    val catalog=remember{JSONArray(context.assets.open("subjects.json").bufferedReader().use{it.readText()})}
    var q by remember{mutableStateOf("")}
    AppField("Tìm môn học",q,{q=it})
    for(i in 0 until catalog.length()){
        val row=catalog.getJSONObject(i);val code=row.getString("code");val title=row.getString("title")
        if(!normalized("$code $title").contains(normalized(q))) continue
        val exists=s.subjects.any{it.code.equals(code,true)||it.title.equals(title,true)}
        SurfaceCard { AppText("$code · $title"); AppButton(if(exists)"Đã thêm" else "Thêm môn",{s.saveSubject(code,title,"","",false)},enabled=!exists) }
    }
}

@Composable fun ProgressEditor(task:StudyTask,s:AppData){
    SurfaceCard {
        AppText("Tiến độ: ${task.progress}%")
        LinearProgressIndicator(progress={task.progress/100f},modifier=Modifier.fillMaxWidth())
        Slider(value=task.progress.toFloat(),onValueChange={v->val n=v.toInt();s.updateTask(task.id){it.copy(progress=n,status=when(n){0->"Chưa hoàn thành";100->"Hoàn thành";else->"Đang thực hiện"})}},valueRange=0f..100f,steps=19)
        AppText(when{task.status=="Hoàn thành"->"Đã hoàn thành";runCatching{LocalDate.parse(task.deadline).isBefore(LocalDate.now())}.getOrDefault(false)->"Quá hạn";else->"Chưa đến hạn"})
    }
}

@Composable fun VoiceInput(autoStart: Boolean = false, onStarted: () -> Unit = {}, onText:(String)->Unit){
    var error by remember{mutableStateOf("")}
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
        if(result.resultCode==Activity.RESULT_OK){result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onText)}
    }
    val startVoice: () -> Unit = {
        runCatching{launcher.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"vi-VN"))}.onFailure{error="Thiết bị không hỗ trợ nhận diện giọng nói"}
    }
    LaunchedEffect(autoStart) { if (autoStart) { onStarted(); startVoice() } }
    SoftButton("Nhập tên bằng giọng nói",startVoice,Modifier.fillMaxWidth())
    if(error.isNotEmpty()) AppText(error)
}
