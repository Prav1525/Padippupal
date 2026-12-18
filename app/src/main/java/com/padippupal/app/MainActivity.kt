package com.padippupal.app

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.padippupal.app.ui.theme.PadippuPal
import com.padippupal.app.ui.theme.PadippuPalTheme
import com.padippupal.app.ui.theme.ThemeMode
import com.padippupal.app.ui.theme.formatBoardBadge
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            PadippuPalApp(
                onThemeResolved = { isDark ->
                    val style = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                }
            )
        }
    }
}

private enum class Page {
    HOME,
    PLANNER,
    PROFILE,
    CURRICULUM,
    LESSON_SETUP,
    TUTOR,
    SCAN,
    PDF,
    EXAM_MASTER,
    SETUP
}

@Composable
private fun PadippuPalApp(onThemeResolved: (Boolean) -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("padippupal_profile", Context.MODE_PRIVATE) }
    val profileId = remember {
        prefs.getString("profile_id", null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString("profile_id", it).apply()
        }
    }

    var page by remember { mutableStateOf(Page.HOME) }
    BackHandler(enabled = page != Page.HOME) { page = Page.HOME }

    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var name by remember { mutableStateOf(prefs.getString("student_name", "") ?: "") }
    var grade by remember { mutableStateOf(prefs.getString("grade", "6") ?: "6") }
    var board by remember { mutableStateOf(prefs.getString("board", "Tamil Nadu State Board") ?: "Tamil Nadu State Board") }
    var medium by remember { mutableStateOf(prefs.getString("medium", "English") ?: "English") }
    var themeMode by remember { mutableStateOf(ThemeMode.fromStorage(prefs.getString("theme_mode", null))) }

    LaunchedEffect(name, grade, board, medium, language, themeMode) {
        prefs.edit()
            .putString("student_name", name)
            .putString("grade", grade)
            .putString("board", board)
            .putString("medium", medium)
            .putString("language", language)
            .putString("theme_mode", themeMode.storageKey)
            .apply()
    }

    // Wake the curriculum API while the learner is choosing what to study. Render's
    // current Free web service can spin down after idle; this tiny health request runs
    // off the UI thread and carries no learner data, so the first Teach tap is less likely
    // to pay the full cold-start delay.
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val base = BuildConfig.CURRICULUM_API_BASE_URL.trim().trimEnd('/')
            if (base.startsWith("https://")) {
                runCatching {
                    val connection = (URL("$base/health").openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 3_000
                        readTimeout = 65_000
                        useCaches = false
                    }
                    try {
                        connection.responseCode
                    } finally {
                        connection.disconnect()
                    }
                }
            }
        }
    }

    val tamil = language == "தமிழ்"
    val showShellChrome = page in listOf(Page.HOME, Page.PLANNER, Page.PROFILE, Page.CURRICULUM)

    PadippuPalTheme(themeMode = themeMode) {
        val palette = PadippuPal.palette
        DisposableEffect(palette.isDark) {
            onThemeResolved(palette.isDark)
            onDispose {}
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas)
        ) {
            Scaffold(
                containerColor = palette.canvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (showShellChrome) {
                        PadippuPalTopBar(
                            tamil = tamil,
                            studentName = name,
                            onToggleLanguage = { language = if (tamil) "English" else "தமிழ்" },
                            onOpenProfile = { page = Page.PROFILE }
                        )
                    }
                }
            ) { padding ->
                val shellModifier = Modifier.padding(padding)
                val fullScreenModifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()

                when (page) {
                    Page.HOME -> Home(
                        tamil = tamil,
                        name = name,
                        grade = grade,
                        board = board,
                        go = { page = it },
                        modifier = shellModifier
                    )
                    Page.PLANNER -> PlannerScreen(
                        profileId = profileId,
                        onBack = { page = Page.HOME },
                        modifier = shellModifier.padding(bottom = 84.dp)
                    )
                    Page.PROFILE -> ProfileScreen(
                        tamil = tamil,
                        name = name,
                        grade = grade,
                        board = board,
                        medium = medium,
                        language = language,
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it },
                        onEdit = { page = Page.SETUP },
                        onOpenRevisionPdf = { page = Page.PDF },
                        modifier = shellModifier
                    )
                    Page.CURRICULUM -> CurriculumConnectionScreen(
                        grade = grade.toIntOrNull() ?: 6,
                        board = board,
                        medium = medium,
                        onBack = { page = Page.HOME },
                        modifier = shellModifier.padding(bottom = 84.dp)
                    )
                    Page.LESSON_SETUP -> TutorScreen(
                        grade = grade.toIntOrNull() ?: 6,
                        board = board,
                        medium = medium,
                        appLanguage = language,
                        studentName = name,
                        onBack = { page = Page.HOME },
                        modifier = fullScreenModifier,
                        setupOnly = true,
                        onStartTeaching = { page = Page.TUTOR }
                    )
                    Page.TUTOR -> TutorScreen(
                        grade = grade.toIntOrNull() ?: 6,
                        board = board,
                        medium = medium,
                        appLanguage = language,
                        studentName = name,
                        onBack = { page = Page.HOME },
                        modifier = fullScreenModifier
                    )
                    Page.SCAN -> DiaryScanScreen(
                        profileId = profileId,
                        grade = grade.toIntOrNull() ?: 6,
                        board = board,
                        medium = medium,
                        language = language,
                        onBack = { page = Page.HOME },
                        onSaved = { page = Page.PLANNER },
                        modifier = fullScreenModifier
                    )
                    Page.PDF -> RevisionPdfScreen(
                        profileId = profileId,
                        studentName = name,
                        grade = grade.toIntOrNull() ?: 6,
                        board = board,
                        medium = medium,
                        lessonTitle = "Class $grade · ${formatBoardBadge(board)}",
                        onBack = { page = Page.PROFILE },
                        modifier = fullScreenModifier
                    )
                    Page.EXAM_MASTER -> ExamMasterScreen(
                        studentName = name,
                        board = board,
                        medium = medium,
                        onBack = { page = Page.HOME },
                        modifier = fullScreenModifier
                    )
                    Page.SETUP -> SetupScreen(
                        tamil = tamil,
                        name = name,
                        grade = grade,
                        board = board,
                        medium = medium,
                        language = language,
                        setName = { name = it },
                        setGrade = { grade = it },
                        setBoard = { board = it },
                        setMedium = { medium = it },
                        setLanguage = { language = it },
                        onDone = { page = Page.PROFILE },
                        modifier = fullScreenModifier
                    )
                }
            }

            if (showShellChrome) {
                FloatingPillBottomNav(
                    currentPage = page,
                    tamil = tamil,
                    onSelect = { page = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun PadippuPalTopBar(
    tamil: Boolean,
    studentName: String,
    onToggleLanguage: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val palette = PadippuPal.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PadippuPalMark(size = 34.dp)
                Text(
                    text = "PadippuPal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.inkPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LanguageTogglePill(tamil = tamil, onToggle = onToggleLanguage)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.sageSoft)
                        .clickable(onClick = onOpenProfile)
                        .semantics { contentDescription = "Open profile" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = studentName.trim().takeIf { it.isNotEmpty() }?.take(1)?.uppercase() ?: "P",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.sageInk
                    )
                }
            }
        }
        HorizontalDivider(color = palette.hairline, thickness = 1.dp)
    }
}

@Composable
private fun PadippuPalMark(size: Dp) {
    val palette = PadippuPal.palette
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(palette.heroSurface),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Eco,
            contentDescription = null,
            tint = palette.heroPillSurface,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
private fun LanguageTogglePill(tamil: Boolean, onToggle: () -> Unit) {
    val palette = PadippuPal.palette
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = palette.surfaceSubtle,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onToggle)
            .semantics { contentDescription = "Change language" }
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LanguageSegment(label = "EN", active = !tamil)
            LanguageSegment(label = "த", active = tamil)
        }
    }
}

@Composable
private fun LanguageSegment(label: String, active: Boolean) {
    val palette = PadippuPal.palette
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) palette.surface else Color.Transparent)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) palette.inkPrimary else palette.inkMuted
        )
    }
}

@Composable
private fun FloatingPillBottomNav(
    currentPage: Page,
    tamil: Boolean,
    onSelect: (Page) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PadippuPal.palette
    val items = listOf(
        NavDestination(
            page = Page.HOME,
            label = if (tamil) "முகப்பு" else "Home",
            activeIcon = Icons.Filled.Home,
            inactiveIcon = Icons.Outlined.Home
        ),
        NavDestination(
            page = Page.PLANNER,
            label = if (tamil) "திட்டம்" else "Plan",
            activeIcon = Icons.Filled.CalendarMonth,
            inactiveIcon = Icons.Outlined.CalendarMonth
        ),
        NavDestination(
            page = Page.PROFILE,
            label = if (tamil) "நீ" else "You",
            activeIcon = Icons.Filled.Person,
            inactiveIcon = Icons.Outlined.Person
        )
    )

    Surface(
        modifier = modifier.widthIn(min = 264.dp, max = 320.dp),
        shape = RoundedCornerShape(999.dp),
        color = palette.navPillSurface,
        shadowElevation = if (palette.isDark) 2.dp else 8.dp,
        border = BorderStroke(1.dp, palette.navPillBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = currentPage == item.page || (item.page == Page.HOME && currentPage == Page.CURRICULUM)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) palette.navActiveContainer else Color.Transparent)
                        .clickable { onSelect(item.page) }
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                            contentDescription = item.label,
                            tint = if (selected) palette.navActiveContent else palette.navInactiveContent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) palette.navActiveContent else palette.navInactiveContent,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private data class NavDestination(
    val page: Page,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

@Composable
private fun Home(
    tamil: Boolean,
    name: String,
    grade: String,
    board: String,
    go: (Page) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PadippuPal.palette
    val boardTag = formatBoardBadge(board)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 112.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (tamil) "உன் கற்றல் இடம்" else "YOUR LEARNING SPACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = if (name.isNotBlank()) {
                        if (tamil) "வணக்கம், $name" else "Hello, $name"
                    } else {
                        if (tamil) "வணக்கம், நண்பா!" else "Ready to understand more?"
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.inkPrimary
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = palette.heroSurface
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    BotanicalHeroAccent(
                        color = palette.heroOrnament,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.heroPillSurface
                        ) {
                            Text(
                                text = if (tamil) "உன் தனிப்பட்ட ஆசிரியர்" else "YOUR PERSONAL TUTOR",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.heroPillText,
                                letterSpacing = 0.9.sp
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (tamil) "புரியும் வரை கற்போம்." else "Let’s make it make sense.",
                                fontSize = 27.sp,
                                lineHeight = 33.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.heroOnSurface,
                                letterSpacing = (-0.3).sp
                            )
                            Text(
                                text = if (tamil) "ஆங்கிலம், தமிழ் அல்லது தங்கிலீஷ் · குரல் & படங்கள்"
                                else "English, Tamil or Tanglish · Voice & visuals",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.heroSubtext
                            )
                        }

                        Spacer(Modifier.height(2.dp))

                        Button(
                            onClick = { go(Page.LESSON_SETUP) },
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.heroCtaSurface,
                                contentColor = palette.heroCtaText
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(if (tamil) "பாடத்தைத் தொடங்கு" else "Start learning", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (tamil) "விரைவு செயல்கள்" else "Quick actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeBentoCard(
                        title = if (tamil) "வீட்டுப்பாடத்தை ஸ்கேன் செய்" else "Scan homework",
                        subtitle = if (tamil) "டைரி குறிப்புகள் → திட்டம்" else "Diary to plan",
                        icon = Icons.Default.DocumentScanner,
                        badgeBackground = palette.terracottaSoft,
                        badgeTint = palette.terracottaInk,
                        onClick = { go(Page.SCAN) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    HomeBentoCard(
                        title = if (tamil) "தேர்வுக்குப் பயிற்சி" else "Exam practice",
                        subtitle = if (tamil) "வினாத்தாள் & விடைகள்" else "Papers & keys",
                        icon = Icons.Default.Quiz,
                        badgeBackground = palette.sageSoft,
                        badgeTint = palette.sageInk,
                        onClick = { go(Page.EXAM_MASTER) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { go(Page.CURRICULUM) },
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(21.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (tamil) "பாடத்திட்டத்துடன் இணை" else "Connect your syllabus",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.accentSoft
                        ) {
                            Text(
                                text = "Class $grade · $boardTag",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accentOnSoft
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open syllabus connection",
                        tint = palette.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBentoCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeBackground: Color,
    badgeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PadippuPal.palette
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BotanicalHeroAccent(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stemPath = Path().apply {
            moveTo(w * 0.62f, h * 1.05f)
            cubicTo(w * 0.68f, h * 0.72f, w * 0.80f, h * 0.62f, w * 1.04f, h * 0.44f)
        }
        drawPath(
            path = stemPath,
            color = color.copy(alpha = 0.65f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
        val softWave = Path().apply {
            moveTo(w * 0.68f, h * 1.05f)
            cubicTo(w * 0.76f, h * 0.80f, w * 0.88f, h * 0.72f, w * 1.04f, h * 0.60f)
            lineTo(w * 1.04f, h * 1.05f)
            close()
        }
        drawPath(path = softWave, color = color.copy(alpha = 0.28f))
        drawCircle(
            color = color.copy(alpha = 0.45f),
            radius = 8.dp.toPx(),
            center = Offset(w * 0.83f, h * 0.56f)
        )
        drawCircle(
            color = color.copy(alpha = 0.35f),
            radius = 5.dp.toPx(),
            center = Offset(w * 0.89f, h * 0.49f)
        )
    }
}

@Composable
private fun ProfileScreen(
    tamil: Boolean,
    name: String,
    grade: String,
    board: String,
    medium: String,
    language: String,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onEdit: () -> Unit,
    onOpenRevisionPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PadippuPal.palette
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 112.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (tamil) "உன் சுயவிவரம்" else "Your profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary
                )
                Text(
                    text = if (tamil) "சரியான வகுப்பு மற்றும் மொழியில் கற்க உதவும்."
                    else "Tailors lessons to your class, board, and explanation language.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.hairline)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PadippuPalMark(size = 48.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = name.ifBlank { if (tamil) "மாணவர் சுயவிவரம்" else "Your learner profile" },
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "Class $grade · ${formatBoardBadge(board)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkMuted
                            )
                        }
                    }

                    HorizontalDivider(color = palette.hairline)
                    ProfileDetailRow("Class", "Grade $grade")
                    ProfileDetailRow("Board", board)
                    ProfileDetailRow("Textbook medium", medium)
                    ProfileDetailRow("App language", language)

                    Button(
                        onClick = onEdit,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.heroSurface,
                            contentColor = palette.heroOnSurface
                        )
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (tamil) "விவரங்களை மாற்று" else "Edit student details", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.hairline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (tamil) "தோற்றம்" else "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.surfaceSubtle)
                            .border(1.dp, palette.hairline, RoundedCornerShape(999.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = mode == themeMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) palette.surface else Color.Transparent)
                                    .clickable { onThemeModeChange(mode) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) palette.inkPrimary else palette.inkMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenRevisionPdf),
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (tamil) "திருப்புதல் PDF முன்னோட்டம்" else "Revision sheet preview",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = if (tamil) "அச்சிடத் தயாரான குறிப்பு மாதிரி" else "Printable A4 summary template",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = palette.inkMuted
                    )
                }
            }
        }

        item {
            Text(
                text = if (tamil) "செயலி விளக்க மொழி, பாடநூல் மொழியிலிருந்து தனிப்பட்டது."
                else "Explanation language is kept separate from your textbook medium.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    val palette = PadippuPal.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = palette.inkMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = palette.inkPrimary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupScreen(
    tamil: Boolean,
    name: String,
    grade: String,
    board: String,
    medium: String,
    language: String,
    setName: (String) -> Unit,
    setGrade: (String) -> Unit,
    setBoard: (String) -> Unit,
    setMedium: (String) -> Unit,
    setLanguage: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PadippuPal.palette
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onDone) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.inkPrimary
                )
            }
            PadippuPalMark(size = 34.dp)
            Text(
                text = if (tamil) "உன் சுயவிவரம் அமை" else "Set up your buddy",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.inkPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = setName,
                label = { Text("Student name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            GradeDropdownPicker(
                label = "Class / standard",
                value = grade,
                options = (1..12).map { it.toString() },
                onPick = setGrade
            )

            OptionPillGroup(
                label = "Education board",
                options = listOf("CBSE", "Tamil Nadu State Board"),
                selected = board,
                onSelect = setBoard
            )

            OptionPillGroup(
                label = "Textbook medium",
                options = listOf("English", "Tamil"),
                selected = medium,
                onSelect = setMedium
            )

            OptionPillGroup(
                label = "App explanation language",
                options = listOf("English", "Tanglish", "தமிழ்"),
                selected = language,
                onSelect = setLanguage
            )
        }

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.heroSurface,
                contentColor = palette.heroOnSurface
            )
        ) {
            Text(if (tamil) "சேமி" else "Save my details", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(18.dp)
            )
        }
    }
}

@Composable
private fun OptionPillGroup(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val palette = PadippuPal.palette
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val active = option == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(option) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) palette.accentSoft else palette.surface,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) palette.accent else palette.hairline
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (active) palette.accentOnSoft else palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradeDropdownPicker(
    label: String,
    value: String,
    options: List<String>,
    onPick: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = "Class $value",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text("Class $option") },
                    onClick = {
                        onPick(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
