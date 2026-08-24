package com.manna.alnasr.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manna.alnasr.data.*
import kotlinx.coroutines.flow.collectLatest

private enum class Screen { LOGIN, HOME }

@Composable
fun AlNasrApp(repo: AppRepository) {
    var dark by remember { mutableStateOf(true) }
    var screen by remember { mutableStateOf(Screen.LOGIN) }
    var user by remember { mutableStateOf<User?>(null) }
    AlNasrTheme(dark) {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize()) {
                if (screen == Screen.LOGIN) LoginScreen(repo, dark, { dark = !dark }) { u -> user = u; screen = Screen.HOME }
                else RoleShell(repo, user!!, dark, { dark = !dark }) { user = null; screen = Screen.LOGIN }
            }
        }
    }
}

@Composable
private fun LoginScreen(repo: AppRepository, dark: Boolean, toggleTheme: () -> Unit, onLogin: (User) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AmbientBackground()
        Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BrandCompact()
                TextButton(onClick = toggleTheme) { Text(if (dark) "☀ نهاري" else "◐ ليلي") }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .94f))
            ) {
                Column(Modifier.padding(26.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("منصة النصر", fontSize = 34.sp, fontWeight = FontWeight.Black)
                    Text("لحفظ الحديث الشريف", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("دخول آمن حسب الصلاحية", color = MaterialTheme.colorScheme.onSurface.copy(alpha=.65f), fontSize = 13.sp)
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("البريد الإلكتروني") }, singleLine = true)
                    OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("كلمة المرور") }, singleLine = true)
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Button(onClick = {
                        val u = repo.login(email, password)
                        if (u == null) error = "بيانات الدخول غير صحيحة" else onLogin(u)
                    }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp)) { Text("دخول") }
                    HorizontalDivider()
                    Text("حسابات العرض", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    DemoAccount("الإدارة", "admin@alnasr.app", "Admin123!") { email = it.first; password = it.second }
                    DemoAccount("المحفظة", "teacher@alnasr.app", "Teacher123!") { email = it.first; password = it.second }
                    DemoAccount("الأسرة", "family@alnasr.app", "Family123!") { email = it.first; password = it.second }
                }
            }
            Text("Offline First · البيانات محفوظة على الجهاز", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha=.55f))
        }
    }
}

@Composable
private fun DemoAccount(title: String, email: String, pass: String, use: (Pair<String,String>) -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable { use(email to pass) }, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.55f)) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(email, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha=.55f))
        }
    }
}

@Composable
private fun RoleShell(repo: AppRepository, user: User, dark: Boolean, toggleTheme: () -> Unit, logout: () -> Unit) {
    var tab by remember(user.role) { mutableIntStateOf(0) }
    val snapshot by repo.state.collectAsState()
    val tabs = when(user.role) {
        UserRole.ADMIN -> listOf("الرئيسية","الطلاب","الحلقات","التقارير","المزيد")
        UserRole.TEACHER -> listOf("الرئيسية","الحضور","الحفظ","الطلاب")
        UserRole.FAMILY -> listOf("الرئيسية","التقدم","الحضور","الإنجازات")
    }
    Scaffold(
        topBar = { AppTopBar(user, dark, toggleTheme, logout) },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { i, t -> NavigationBarItem(selected = tab==i, onClick={tab=i}, icon={Text(listOf("⌂","◉","▤","⌁","⋯").getOrElse(i){"•"})}, label={Text(t, fontSize=10.sp)}) }
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).background(MaterialTheme.colorScheme.background)) {
            when(user.role) {
                UserRole.ADMIN -> when(tab) {
                    0 -> AdminHome(snapshot)
                    1 -> StudentsScreen(repo, snapshot, true)
                    2 -> CirclesScreen(repo, snapshot)
                    3 -> ReportsScreen(repo, snapshot)
                    else -> AdminMore(repo, snapshot)
                }
                UserRole.TEACHER -> when(tab) {
                    0 -> TeacherHome(snapshot, user)
                    1 -> AttendanceScreen(repo, snapshot)
                    2 -> MemorizationScreen(repo, snapshot)
                    else -> StudentsScreen(repo, snapshot, false)
                }
                UserRole.FAMILY -> FamilyArea(snapshot, user, tab)
            }
        }
    }
}

@Composable
private fun AppTopBar(user: User, dark: Boolean, toggleTheme: () -> Unit, logout: () -> Unit) {
    TopAppBar(
        title = { Column { Text("منصة النصر", fontWeight = FontWeight.Black); Text(roleName(user.role), fontSize=10.sp, color=MaterialTheme.colorScheme.primary) } },
        navigationIcon = { Box(Modifier.padding(start=12.dp).size(34.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment=Alignment.Center) { Text("ن", color=MaterialTheme.colorScheme.onPrimary, fontWeight=FontWeight.Black) } },
        actions = { TextButton(onClick=toggleTheme){Text(if(dark)"☀" else "◐")}; TextButton(onClick=logout){Text("خروج")} }
    )
}

private fun roleName(role: UserRole) = when(role){UserRole.ADMIN->"الإدارة";UserRole.TEACHER->"المحفظة";UserRole.FAMILY->"الأسرة"}

@Composable
private fun AdminHome(s: AppSnapshot) = ScreenColumn {
    HeroCard("مركز إدارة حلقات الحديث", "متابعة الطلاب والحفظ والحضور والتقارير من مكان واحد")
    MetricGrid(listOf("الطلاب" to s.students.size.toString(), "الحلقات" to s.circles.size.toString(), "الكتب" to s.books.size.toString(), "الشهادات" to s.certificates.size.toString()))
    SectionTitle("النشاط اليوم")
    SimpleCard("الحضور", "${s.attendance.count{it.status=="حاضر"}} حاضر · ${s.attendance.count{it.status=="غائب"}} غائب")
    SimpleCard("الحفظ", "${s.progress.sumOf{it.memorized}} حديثًا مسجلاً في سجلات التقدم")
    SectionTitle("الكتب المعتمدة")
    s.books.take(4).forEach { SimpleCard(it.title, "${it.hadithCount} حديث · ${it.level}") }
}

@Composable
private fun TeacherHome(s: AppSnapshot, user: User) = ScreenColumn {
    HeroCard("أهلاً ${user.name}", "ابدئي جلسة اليوم وسجلي الحضور والحفظ والمراجعة")
    MetricGrid(listOf("طلاب" to s.students.size.toString(), "حاضر اليوم" to s.attendance.count{it.status=="حاضر"}.toString(), "تقييمات" to s.progress.size.toString(), "متوسط" to (if(s.progress.isEmpty())"0" else String.format("%.1f",s.progress.map{it.rating}.average()))))
    SectionTitle("آخر التقييمات")
    s.progress.takeLast(4).reversed().forEach { p ->
        val student=s.students.firstOrNull{it.id==p.studentId}; val book=s.books.firstOrNull{it.id==p.bookId}
        SimpleCard(student?.name?:"طالب", "${book?.title?:"كتاب"} · تقييم ${p.rating}/5 · حفظ ${p.memorized}")
    }
}

@Composable
private fun StudentsScreen(repo: AppRepository, s: AppSnapshot, editable: Boolean) {
    var add by remember { mutableStateOf(false) }
    ScreenColumn {
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically){SectionTitle("الطلاب"); if(editable) Button(onClick={add=true}){Text("+ طالب")}}
        s.students.forEach { st ->
            val c=s.circles.firstOrNull{it.id==st.circleId}
            SimpleCard(st.name, "${st.age} سنة · ${c?.name?:"بدون حلقة"} · ${st.points} نقطة")
        }
    }
    if(add) StudentDialog(s, onDismiss={add=false}){n,a,c,g,p->repo.addStudent(n,a,c,g,p);add=false}
}

@Composable
private fun StudentDialog(s: AppSnapshot, onDismiss:()->Unit, save:(String,Int,Int,String,String)->Unit){
    var name by remember{mutableStateOf("")};var age by remember{mutableStateOf("12")};var guardian by remember{mutableStateOf("")};var phone by remember{mutableStateOf("")};var circle by remember{mutableIntStateOf(s.circles.firstOrNull()?.id?:0)}
    AlertDialog(onDismissRequest=onDismiss,title={Text("إضافة طالب")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(name,{name=it},label={Text("الاسم")});OutlinedTextField(age,{age=it},label={Text("العمر")});OutlinedTextField(guardian,{guardian=it},label={Text("ولي الأمر")});OutlinedTextField(phone,{phone=it},label={Text("الجوال")});Text("الحلقة");s.circles.forEach{FilterChip(selected=circle==it.id,onClick={circle=it.id},label={Text(it.name)})}}},confirmButton={Button(onClick={if(name.isNotBlank())save(name,age.toIntOrNull()?:12,circle,guardian,phone)}){Text("حفظ")}},dismissButton={TextButton(onClick=onDismiss){Text("إلغاء")}})
}

@Composable
private fun CirclesScreen(repo: AppRepository, s: AppSnapshot){
    var add by remember{mutableStateOf(false)}
    ScreenColumn { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){SectionTitle("الحلقات");Button(onClick={add=true}){Text("+ حلقة")}};s.circles.forEach{c->SimpleCard(c.name,"${c.teacherName} · ${c.days} · ${c.time}")}}
    if(add){var n by remember{mutableStateOf("")};var t by remember{mutableStateOf("")};var d by remember{mutableStateOf("")};var time by remember{mutableStateOf("")};AlertDialog(onDismissRequest={add=false},title={Text("حلقة جديدة")},text={Column{OutlinedTextField(n,{n=it},label={Text("اسم الحلقة")});OutlinedTextField(t,{t=it},label={Text("المحفظة")});OutlinedTextField(d,{d=it},label={Text("الأيام")});OutlinedTextField(time,{time=it},label={Text("الوقت")})}},confirmButton={Button(onClick={repo.addCircle(n,t,d,time);add=false}){Text("حفظ")}},dismissButton={TextButton(onClick={add=false}){Text("إلغاء")}})}
}

@Composable
private fun AttendanceScreen(repo: AppRepository, s: AppSnapshot)=ScreenColumn{
    SectionTitle("الحضور اليومي")
    s.students.forEach{st->val record=s.attendance.lastOrNull{it.studentId==st.id};Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(st.name,fontWeight=FontWeight.Bold);Text(record?.status?:"غير مسجل",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.6f));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={repo.markAttendance(st.id,"حاضر")}){Text("حاضر")};OutlinedButton(onClick={repo.markAttendance(st.id,"غائب")}){Text("غائب")};TextButton(onClick={repo.markAttendance(st.id,"متأخر")}){Text("متأخر")}}}}}
}

@Composable
private fun MemorizationScreen(repo: AppRepository, s: AppSnapshot){
    var student by remember{mutableIntStateOf(s.students.firstOrNull()?.id?:0)};var book by remember{mutableIntStateOf(s.books.firstOrNull()?.id?:0)};var mem by remember{mutableStateOf("")};var rev by remember{mutableStateOf("")};var rate by remember{mutableIntStateOf(5)};var note by remember{mutableStateOf("")}
    ScreenColumn {SectionTitle("تسجيل الحفظ والمراجعة");Text("الطالب");FlowChips(s.students.map{it.id to it.name},student){student=it};Text("الكتاب");FlowChips(s.books.map{it.id to it.title},book){book=it};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(mem,{mem=it},Modifier.weight(1f),label={Text("الحفظ")});OutlinedTextField(rev,{rev=it},Modifier.weight(1f),label={Text("المراجعة")})};Text("التقييم");Row{(1..5).forEach{i->FilterChip(selected=rate==i,onClick={rate=i},label={Text("$i")})}};OutlinedTextField(note,{note=it},Modifier.fillMaxWidth(),label={Text("ملاحظات")});Button(onClick={repo.saveProgress(student,book,mem.toIntOrNull()?:0,rev.toIntOrNull()?:0,rate,note);mem="";rev="";note=""},Modifier.fillMaxWidth()){Text("حفظ التقييم")}}
}

@Composable
private fun ReportsScreen(repo: AppRepository, s: AppSnapshot){
    val context=LocalContext.current
    ScreenColumn {SectionTitle("التقارير");MetricGrid(listOf("حضور" to s.attendance.count{it.status=="حاضر"}.toString(),"غياب" to s.attendance.count{it.status=="غائب"}.toString(),"حفظ" to s.progress.sumOf{it.memorized}.toString(),"شهادات" to s.certificates.size.toString()));Button(onClick={val csv=buildString{append("الطالب,الحضور,الحفظ,المراجعة\n");s.students.forEach{st->append("${st.name},${s.attendance.count{it.studentId==st.id&&it.status=="حاضر"}},${s.progress.filter{it.studentId==st.id}.sumOf{it.memorized}},${s.progress.filter{it.studentId==st.id}.sumOf{it.reviewed}}\n")}};context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/csv";putExtra(Intent.EXTRA_TEXT,csv)},"تصدير التقرير"))},Modifier.fillMaxWidth()){Text("تصدير CSV / مشاركة")};s.students.forEach{st->val p=s.progress.filter{it.studentId==st.id};SimpleCard(st.name,"حضور ${s.attendance.count{it.studentId==st.id&&it.status=="حاضر"}} · حفظ ${p.sumOf{it.memorized}} · مراجعة ${p.sumOf{it.reviewed}}")}}
}

@Composable
private fun AdminMore(repo: AppRepository, s: AppSnapshot){
    var addUser by remember{mutableStateOf(false)};var certStudent by remember{mutableIntStateOf(s.students.firstOrNull()?.id?:0)};val context=LocalContext.current
    ScreenColumn {SectionTitle("الكتب");s.books.forEach{SimpleCard(it.title,"${it.hadithCount} حديث · ${it.level}")};SectionTitle("المستخدمون والصلاحيات");Button(onClick={addUser=true}){Text("+ حساب")};s.users.forEach{SimpleCard(it.name,"${roleName(it.role)} · ${it.email}")};SectionTitle("الشهادات");FlowChips(s.students.map{it.id to it.name},certStudent){certStudent=it};Button(onClick={repo.issueCertificate(certStudent,"شهادة إنجاز في حفظ الحديث")}){Text("إصدار شهادة")};s.certificates.forEach{c->val st=s.students.firstOrNull{it.id==c.studentId};SimpleCard(c.title,"${st?.name} · ${c.date}")};SectionTitle("واتساب / مشاركة");OutlinedButton(onClick={context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,"تقرير منصة النصر: عدد الطلاب ${s.students.size}، الحضور ${s.attendance.count{it.status=="حاضر"}}، سجلات الحفظ ${s.progress.size}")},"مشاركة التقرير"))},Modifier.fillMaxWidth()){Text("مشاركة تقرير اليوم")};TextButton(onClick={repo.resetDemo},Modifier.fillMaxWidth()){Text("إعادة بيانات العرض")}}
    if(addUser) UserDialog(s,{addUser=false}){n,e,p,r,link->repo.addUser(n,e,p,r,link);addUser=false}
}

@Composable
private fun UserDialog(s:AppSnapshot,onDismiss:()->Unit,save:(String,String,String,UserRole,Int?)->Unit){var n by remember{mutableStateOf("")};var e by remember{mutableStateOf("")};var p by remember{mutableStateOf("")};var role by remember{mutableStateOf(UserRole.TEACHER)};var linked by remember{mutableIntStateOf(s.students.firstOrNull()?.id?:0)};AlertDialog(onDismissRequest=onDismiss,title={Text("حساب جديد")},text={Column(verticalArrangement=Arrangement.spacedBy(7.dp)){OutlinedTextField(n,{n=it},label={Text("الاسم")});OutlinedTextField(e,{e=it},label={Text("الإيميل")});OutlinedTextField(p,{p=it},label={Text("كلمة المرور")});Row{UserRole.entries.forEach{FilterChip(selected=role==it,onClick={role=it},label={Text(roleName(it))})}};if(role==UserRole.FAMILY){Text("الطالب المرتبط");FlowChips(s.students.map{it.id to it.name},linked){linked=it}}}},confirmButton={Button(onClick={save(n,e,p,role,if(role==UserRole.FAMILY)linked else null)}){Text("إنشاء")}},dismissButton={TextButton(onClick=onDismiss){Text("إلغاء")}})}

@Composable
private fun FamilyArea(s:AppSnapshot,user:User,tab:Int){val st=s.students.firstOrNull{it.id==user.linkedStudentId};val prog=s.progress.filter{it.studentId==st?.id};val att=s.attendance.filter{it.studentId==st?.id};ScreenColumn{when(tab){0->{HeroCard("متابعة ${st?.name?:"الطالب"}","ملخص الحفظ والمراجعة والحضور");MetricGrid(listOf("الحفظ" to prog.sumOf{it.memorized}.toString(),"المراجعة" to prog.sumOf{it.reviewed}.toString(),"الحضور" to att.count{it.status=="حاضر"}.toString(),"النقاط" to (st?.points?:0).toString()))};1->{SectionTitle("التقدم");prog.reversed().forEach{p->val b=s.books.firstOrNull{it.id==p.bookId};SimpleCard(b?.title?:"كتاب","حفظ ${p.memorized} · مراجعة ${p.reviewed} · ${p.rating}/5 · ${p.note}")}};2->{SectionTitle("الحضور");att.reversed().forEach{SimpleCard(it.date,"${it.status}${if(it.note.isNotBlank())" · ${it.note}" else ""}")}};else->{SectionTitle("الإنجازات");SimpleCard("نقاط التميز","${st?.points?:0} نقطة");s.certificates.filter{it.studentId==st?.id}.forEach{SimpleCard(it.title,it.date)};if(s.certificates.none{it.studentId==st?.id})SimpleCard("استمري","ستظهر الشهادات والإنجازات هنا عند اعتمادها")}}}}

@Composable
private fun AmbientBackground(){Canvas(Modifier.fillMaxSize()){drawCircle(Color(0x1830A46C),size.minDimension*.55f,Offset(size.width*.12f,size.height*.1f));drawCircle(Color(0x16D5B36A),size.minDimension*.45f,Offset(size.width*.95f,size.height*.88f));repeat(7){i->drawCircle(Color.White.copy(alpha=.025f),size.minDimension*(.12f+i*.025f),Offset(size.width*.72f,size.height*.25f),style=androidx.compose.ui.graphics.drawscope.Stroke(1f))}}}

@Composable
private fun BrandCompact(){Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primary),contentAlignment=Alignment.Center){Text("ن",fontWeight=FontWeight.Black,color=MaterialTheme.colorScheme.onPrimary,fontSize=20.sp)};Column{Text("منصة النصر",fontWeight=FontWeight.Black);Text("الحديث الشريف",fontSize=10.sp,color=MaterialTheme.colorScheme.onBackground.copy(alpha=.55f))}}}

@Composable
private fun ScreenColumn(content:@Composable ColumnScope.()->Unit){LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Column(verticalArrangement=Arrangement.spacedBy(12.dp),content=content)}}}

@Composable
private fun HeroCard(title:String,sub:String){Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primary.copy(alpha=.14f))){Column(Modifier.padding(22.dp)){Text("مسجد النصر",fontSize=10.sp,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text(title,fontSize=25.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=5.dp));Text(sub,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.62f),fontSize=13.sp,modifier=Modifier.padding(top=7.dp))}}}

@Composable
private fun MetricGrid(items:List<Pair<String,String>>){Column(verticalArrangement=Arrangement.spacedBy(8.dp)){items.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{(l,v)->Card(Modifier.weight(1f),shape=RoundedCornerShape(17.dp)){Column(Modifier.padding(14.dp)){Text(v,fontSize=23.sp,fontWeight=FontWeight.Black,color=MaterialTheme.colorScheme.primary);Text(l,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.58f))}}};if(row.size==1)Spacer(Modifier.weight(1f))}}}}

@Composable
private fun SectionTitle(t:String){Text(t,fontSize=18.sp,fontWeight=FontWeight.Black)}

@Composable
private fun SimpleCard(title:String,sub:String){Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(15.dp)){Text(title,fontWeight=FontWeight.Bold);Text(sub,fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.58f),modifier=Modifier.padding(top=4.dp))}}}

@Composable
private fun FlowChips(items:List<Pair<Int,String>>,selected:Int,onSelect:(Int)->Unit){Column(verticalArrangement=Arrangement.spacedBy(5.dp)){items.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{(id,n)->FilterChip(selected=selected==id,onClick={onSelect(id)},label={Text(n,fontSize=10.sp)})}}}}}
