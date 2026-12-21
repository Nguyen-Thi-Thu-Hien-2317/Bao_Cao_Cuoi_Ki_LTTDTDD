package com.nhom16.studyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private var widgetRequest by mutableStateOf<Pair<String, Int>?>(null)
    private fun readWidgetRequest(intent: android.content.Intent) {
        intent.getStringExtra(StudyWidget.ACTION)?.let {
            widgetRequest = it to intent.getIntExtra(StudyWidget.TASK, 0)
            intent.removeExtra(StudyWidget.ACTION)
        }
    }
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        readWidgetRequest(intent)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw edge-to-edge consistently on Android 14/15 (Pixel 7 / API 34-35).
        // Compose adds the safe areas in the header / bottom navigation / login.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            // Bỏ dải tương phản màu xám do hệ thống có thể chèn dưới thanh tab.
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        readWidgetRequest(intent)
        setContent { Nhom16App(widgetRequest) { widgetRequest = null } }
    }
}

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily=FontFamily.Serif,fontSize=15.sp),
    bodyMedium = TextStyle(fontFamily=FontFamily.Serif,fontSize=14.sp),
    titleLarge = TextStyle(fontFamily=FontFamily.Serif,fontSize=21.sp,fontWeight=FontWeight.Bold),
    labelLarge = TextStyle(fontFamily=FontFamily.Serif,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
)

@Composable
fun Nhom16App(widgetRequest: Pair<String, Int>? = null, consumeWidgetRequest: () -> Unit = {}) {
    val context=androidx.compose.ui.platform.LocalContext.current
    val model=remember { AppData(context.applicationContext) }
    var route by remember { mutableIntStateOf(1) }
    LaunchedEffect(model.sqlRevision) { if(model.sqlBusy) model.flushSql() }
    val history=remember { mutableStateListOf<Int>() }
    val navigate: (Int)->Unit = { destination ->
        if(destination in 1..47 && destination != route) { if(route==1) model.widgetVisible(destination==2); history.add(route);route=destination }
    }
    LaunchedEffect(widgetRequest, route, model.sqlBusy, model.sqlError) {
        val request = widgetRequest ?: return@LaunchedEffect
        if (route == 1 || model.sqlBusy || model.sqlError.isNotBlank()) return@LaunchedEffect
        if (route in 40..44) { consumeWidgetRequest(); return@LaunchedEffect }
        consumeWidgetRequest()
        when (request.first) {
            "add", "voice" -> { model.currentTaskId = 0; model.widgetVoice = request.first == "voice"; navigate(19) }
            "calendar" -> navigate(21)
            "task" -> if (model.tasks.any { it.id == request.second }) { model.currentTaskId = request.second; navigate(20) }
            else -> navigate(2)
        }
    }
    val back: ()->Unit = {
        if(history.isNotEmpty()) route=history.removeAt(history.lastIndex)
        else route=if(route in 40..44) 40 else if(route==1)1 else 2
        if(route==1) { model.endSqlSession(); model.widgetVisible(false) }
    }
    val logout: ()->Unit = { history.clear();route=1;model.endSqlSession();model.widgetVisible(false) }
    BackHandler(enabled=route!=1) { if(!model.sqlBusy && model.sqlError.isBlank()) back() }
    val dark=model.themeMode=="Tối" || (model.themeMode=="Hệ thống" && isSystemInDarkTheme())
    val scheme=if(dark) darkColorScheme(primary=Palette.Blue,background=Color(0xFF18243B),surface=Color(0xFF23334D))
        else lightColorScheme(primary=Palette.Blue,onPrimary=Color.White,background=Palette.Back,surface=Color.White,
            onSurface=Palette.Ink,outline=Palette.Border)
    MaterialTheme(colorScheme=scheme,typography=AppTypography) {
        if(model.sqlBusy) AlertDialog(onDismissRequest={}, title={Text("Đang lưu SQL")}, text={CircularProgressIndicator()}, confirmButton={})
        else if(model.sqlError.isNotBlank()) AlertDialog(onDismissRequest={}, title={Text("Lỗi đồng bộ")}, text={Text(model.sqlError)}, confirmButton={TextButton(onClick={model.retrySql()}){Text("Thử lại")}}, dismissButton={TextButton(onClick={logout()}){Text("Đăng xuất")}})
        val pageColor = if (dark) Color(0xFF18243B) else pageBackgroundFor(route)
        Box(Modifier.fillMaxSize().background(pageColor),contentAlignment=Alignment.Center) {
            Surface(Modifier.fillMaxWidth().widthIn(max=480.dp).fillMaxHeight(),color=pageColor) {
                if(route==1) {
                    LoginScreen(model,navigate)
                } else {
                    // Recreate scroll state for EACH route. Without this, a new screen
                    // inherits the previous screen's scroll offset and appears to lose its top.
                    key(route) {
                    val admin=route in 40..44
                    val selected=if(admin) when(route){42->41;else->route} else when(route){
                        2->2; 47->3; 46->18; in 3..17->3;in 18..24->18;in 25..26->25;in 27..28->27;else->29
                    }
                    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                    Scaffold(
                        modifier=Modifier.fillMaxSize().imePadding(),
                        // Insets are owned by AppHeader and BottomNav, avoiding double padding.
                        contentWindowInsets=WindowInsets(0,0,0,0),
                        containerColor=pageColor,
                        topBar={ AppHeader(route,back,navigate) },
                        bottomBar={ if(!imeVisible) BottomNav(admin,selected,navigate) }
                    ) { insets ->
                        ResponsiveScrollableScreen(
                            modifier=Modifier.fillMaxSize().padding(insets)
                                .consumeWindowInsets(insets),
                            accent=accentFor(route)
                        ) {
                            when(route) {
                                2 -> HomeScreen(model,navigate)
                                3 -> SubjectListScreen(model,navigate)
                                4 -> SubjectFormScreen(model,navigate)
                                5 -> SubjectDetailScreen(model,navigate)
                                in 6..15 -> RatingScreen(route,model,navigate)
                                16 -> RatingConfirmScreen(model,navigate)
                                17 -> RatingSummaryScreen(model,navigate)
                                18 -> TaskListScreen(model,navigate)
                                19 -> TaskFormScreen(model,navigate)
                                20 -> TaskDetailScreen(model,navigate)
                                21 -> CalendarScreen(model,navigate)
                                22 -> FilterScreen(model,navigate)
                                23 -> RadarScreen(model,navigate)
                                24 -> SuggestionsScreen(model,navigate)
                                25 -> StatisticsScreen(model,navigate)
                                26 -> WeeklyScreen(model,navigate)
                                27 -> NotificationsScreen(model,navigate)
                                28 -> NotificationDetailScreen(model,navigate)
                                29 -> SettingsScreen(model,navigate)
                                30 -> AppearanceScreen(model)
                                31 -> RemindersScreen(model)
                                32 -> AdvancedSettingsScreen(navigate)
                                33 -> LearningGoalScreen(model)
                                34 -> PrivacyScreen(model,navigate)
                                35 -> LanguageScreen(model)
                                36 -> BackupScreen(model)
                                37 -> HelpScreen(model)
                                38 -> ConfirmActionScreen(model,navigate)
                                39 -> ProfileScreen(model)
                                40 -> AdminDashboardScreen(model,navigate)
                                41 -> UserManagementScreen(model,navigate)
                                42 -> UserDetailScreen(model,navigate)
                                43 -> AdminNoticesScreen(model,navigate)
                                44 -> AdminSettingsScreen(model,navigate,logout)
                                45 -> StudentLogoutScreen(model,navigate,logout)
                                46 -> SearchResultsScreen(model,navigate)
                                47 -> SubjectCatalogScreen(model,navigate)
                            }
                        }
                    }
                    } // key(route)
                }
            }
        }
    }
}

@Composable
private fun AppHeader(route:Int,back:()->Unit,navigate:(Int)->Unit) {
    val color=accentFor(route)
    Surface(modifier=Modifier.fillMaxWidth().statusBarsPadding(),color=lightFor(route)) {
        Row(Modifier.fillMaxWidth().padding(start=9.dp,end=13.dp,top=11.dp,bottom=12.dp),verticalAlignment=Alignment.CenterVertically) {
            val main=route in listOf(2,3,18,25,27,29,40,41,43,44)
            if(!main) IconButton(onClick=back,modifier=Modifier.size(42.dp)) {
                Icon(Icons.Outlined.ArrowBack,"Quay lại",tint=Palette.Ink)
            }
            Column(Modifier.weight(1f).padding(start=if(main)11.dp else 0.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                AppText(titleFor(route),size=21.sp,weight=FontWeight.Bold)
                AppText(subtitleFor(route),size=13.sp,color=Palette.Muted,maxLines=2)
            }
            when(route) {
                2 -> IconButton(onClick={navigate(27)}) {Icon(Icons.Outlined.NotificationsNone,"Thông báo",tint=color)}
                3 -> IconButton(onClick={navigate(47)}) {Icon(Icons.Outlined.Add,"Thêm môn học",tint=color)}
                18 -> IconButton(onClick={navigate(19)}) {Icon(Icons.Outlined.Add,"Thêm công việc",tint=color)}
                25 -> IconButton(onClick={navigate(26)}) {Icon(Icons.Outlined.CalendarMonth,"Tiến độ tuần",tint=color)}
                40 -> IconButton(onClick={navigate(44)}) {Icon(Icons.Outlined.Settings,"Cài đặt Admin",tint=color)}
                else -> {}
            }
        }
    }
}

/**
 * Cuộn toàn màn hình: cuộn tự nhiên bằng ngón tay + thanh báo vị trí cuộn có thể kéo.
 * Giới hạn trong phần thân Scaffold, không chạy dưới header/tab bar/gesture area.
 */
@Composable
private fun ResponsiveScrollableScreen(
    modifier: Modifier = Modifier,
    accent: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    BoxWithConstraints(modifier) {
        val viewportPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val maxScroll = scrollState.maxValue.toFloat().coerceAtLeast(0f)
        val fraction = (viewportPx / (viewportPx + maxScroll)).coerceIn(.06f, 1f)
        val trackDp = maxHeight
        val thumbDp = (trackDp * fraction).coerceAtLeast(40.dp).coerceAtMost(trackDp)
        val travelDp = (trackDp - thumbDp).coerceAtLeast(0.dp)
        val ratio = if (maxScroll > 0f) scrollState.value / maxScroll else 0f
        Column(
            Modifier.fillMaxSize().verticalScroll(scrollState)
                .padding(start=16.dp,end=22.dp,top=14.dp,bottom=30.dp),
            verticalArrangement=Arrangement.spacedBy(14.dp),
            content=content
        )
        if (maxScroll > 0f) {
            // Track nhỏ ở cạnh phải, người dùng có thể kéo trực tiếp thumb.
            Box(
                Modifier.align(Alignment.CenterEnd)
                    .width(14.dp).fillMaxHeight()
                    .pointerInput(maxScroll, viewportPx) {
                        detectVerticalDragGestures { change, dragAmount ->
                            change.consume()
                            val thumbTravelPx = (viewportPx * (1f - fraction)).coerceAtLeast(1f)
                            val next = (scrollState.value + dragAmount * maxScroll / thumbTravelPx)
                                .roundToInt().coerceIn(0,scrollState.maxValue)
                            scope.launch { scrollState.scrollTo(next) }
                        }
                    },
                contentAlignment=Alignment.TopCenter
            ) {
                Box(Modifier.width(4.dp).fillMaxHeight()
                    .background(accent.copy(alpha=.09f),RoundedCornerShape(8.dp)))
                Box(Modifier.align(Alignment.TopCenter)
                    .offset(y=travelDp * ratio)
                    .width(5.dp).height(thumbDp)
                    .background(accent.copy(alpha=.72f),RoundedCornerShape(8.dp)))
            }
        }
    }
}
