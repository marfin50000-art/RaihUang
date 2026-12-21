package com.raihuang.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Tx(val title: String, val amount: String, val date: String)
data class Task(val title: String, val reward: Int, val detail: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RaihUangApp() }
    }
}

@Composable
fun RaihUangApp() {
    var loggedIn by remember { mutableStateOf(false) }
    var isAdmin by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("Beranda") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var balance by remember { mutableIntStateOf(25000) }
    var notice by remember { mutableStateOf("Selamat datang di RaihUang!") }
    var withdrawAmount by remember { mutableStateOf("10000") }
    var bank by remember { mutableStateOf("DANA") }
    var completed by remember { mutableStateOf(setOf<String>()) }

    var transactions by remember {
        mutableStateOf(
            listOf(
                Tx("Bonus pendaftaran", "+Rp25.000", "Contoh transaksi"),
                Tx("Tugas survei", "+Rp5.000", "Contoh transaksi")
            )
        )
    }

    val tasks = listOf(
        Task("Isi survei singkat", 5000, "Jawab pertanyaan survei."),
        Task("Baca informasi produk", 3000, "Baca materi informasi."),
        Task("Kunjungi halaman mitra", 2000, "Pelajari halaman mitra.")
    )

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF087F5B)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (!loggedIn) {
                AuthScreen(
                    name = name,
                    onName = { name = it },
                    email = email,
                    onEmail = { email = it },
                    password = password,
                    onPassword = { password = it },
                    onEnter = {
                        loggedIn = true
                        notice = "Mode demo aktif. Data belum tersimpan ke server."
                    }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "RaihUang",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isAdmin) "Panel admin demo"
                                else "Halo, ${name.ifBlank { "Pengguna" }}"
                            )
                        }

                        TextButton(
                            onClick = {
                                isAdmin = !isAdmin
                                page = if (isAdmin) "Admin" else "Beranda"
                            }
                        ) {
                            Text(if (isAdmin) "Mode pengguna" else "Mode admin")
                        }
                    }

                    if (!isAdmin) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(
                                "Beranda", "Tugas", "Tarik",
                                "Riwayat", "Referral"
                            ).forEach { item ->
                                TextButton(onClick = { page = item }) {
                                    Text(item)
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    when (page) {
                        "Beranda" -> HomePage(
                            balance, completed.size, notice
                        )

                        "Tugas" -> TasksPage(
                            tasks, completed
                        ) { task ->
                            if (task !in completed) {
                                completed = completed + task
                                val reward = tasks.first {
                                    it.title == task
                                }.reward

                                balance += reward

                                transactions = listOf(
                                    Tx(
                                        task,
                                        "+Rp${"%,d".format(reward).replace(",", ".")}",
                                        "Baru saja"
                                    )
                                ) + transactions

                                notice = "Imbalan demo ditambahkan."
                            }
                        }

                        "Tarik" -> WithdrawPage(
                            withdrawAmount,
                            { withdrawAmount = it },
                            bank,
                            { bank = it },
                            balance
                        ) {
                            val amount = withdrawAmount.toIntOrNull()

                            if (
                                amount == null ||
                                amount < 10000 ||
                                amount > balance
                            ) {
                                notice = "Nominal tidak valid atau saldo tidak cukup."
                            } else {
                                balance -= amount

                                transactions = listOf(
                                    Tx(
                                        "Penarikan ($bank)",
                                        "-Rp${"%,d".format(amount).replace(",", ".")}",
                                        "Menunggu (demo)"
                                    )
                                ) + transactions

                                notice = "Penarikan dicatat sebagai simulasi."
                            }
                        }

                        "Riwayat" -> HistoryPage(transactions)

                        "Referral" -> ReferralPage {
                            notice = "Kode referral DEMO-RAIH siap dibagikan."
                        }

                        "Admin" -> AdminPage(
                            transactions.size,
                            completed.size,
                            balance
                        )

                        else -> HomePage(balance, completed.size, notice)
                    }

                    Spacer(Modifier.weight(1f))

                    Text(
                        "PROTOTIPE DEMO • Tidak memproses uang sungguhan",
                        Modifier.fillMaxWidth().padding(10.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun AuthScreen(
    name: String,
    onName: (String) -> Unit,
    email: String,
    onEmail: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    onEnter: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "RaihUang",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text("Masuk atau buat akun demo.")

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            name, onName,
            label = { Text("Nama pengguna") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            email, onEmail,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            password, onPassword,
            label = { Text("Kata sandi demo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onEnter,
            modifier = Modifier.fillMaxWidth(),
            enabled = email.isNotBlank() && password.isNotBlank()
        ) {
            Text("Masuk / Daftar")
        }

        Text(
            "Login ini hanya simulasi lokal. Jangan gunakan kata sandi asli."
        )
    }
}

@Composable
fun Panel(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun HomePage(balance: Int, done: Int, notice: String) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Panel("Saldo tersedia") {
                Text(
                    "Rp${"%,d".format(balance).replace(",", ".")}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Saldo simulasi, bukan uang sungguhan.")
            }

            Panel("Ringkasan aktivitas") {
                Text("Tugas selesai: $done")
            }

            Panel("Informasi") {
                Text(notice)
            }
        }
    }
}

@Composable
fun TasksPage(
    tasks: List<Task>,
    completed: Set<String>,
    onComplete: (String) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(
                "Tugas harian",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(tasks) { task ->
            Panel(task.title) {
                Text(task.detail)
                Text("Reward simulasi: Rp${"%,d".format(task.reward)}")

                Button(
                    onClick = { onComplete(task.title) },
                    enabled = task.title !in completed
                ) {
                    Text(
                        if (task.title in completed) "Selesai"
                        else "Selesaikan tugas"
                    )
                }
            }
        }
    }
}

@Composable
fun WithdrawPage(
    amount: String,
    onAmount: (String) -> Unit,
    bank: String,
    onBank: (String) -> Unit,
    balance: Int,
    onSubmit: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Penarikan saldo",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Saldo demo: Rp${"%,d".format(balance)}")

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            amount, onAmount,
            label = { Text("Nominal (Rp)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            bank, onBank,
            label = { Text("Tujuan DANA / bank") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajukan penarikan demo")
        }

        Text("Belum terhubung ke pembayaran sungguhan.")
    }
}

@Composable
fun HistoryPage(transactions: List<Tx>) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(
                "Riwayat transaksi",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(transactions) { tx ->
            Panel(tx.title) {
                Text(tx.amount, fontWeight = FontWeight.Bold)
                Text(tx.date)
            }
        }
    }
}

@Composable
fun ReferralPage(onShare: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Undang teman",
            style = MaterialTheme.typography.titleLarge
        )

        Panel("Kode referral") {
            Text(
                "DEMO-RAIH",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Button(onClick = onShare) {
                Text("Siapkan kode referral")
            }
        }

        Text("Bonus referral masih berupa simulasi.")
    }
}

@Composable
fun AdminPage(txCount: Int, tasksDone: Int, balance: Int) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(
                "Dashboard admin",
                style = MaterialTheme.typography.titleLarge
            )

            Panel("Ringkasan sistem") {
                Text("Transaksi demo: $txCount")
                Text("Tugas selesai: $tasksDone")
                Text("Saldo contoh: Rp${"%,d".format(balance)}")
            }

            Panel("Manajemen") {
                Text("• Pengguna membutuhkan database.")
                Text("• Verifikasi tugas membutuhkan backend.")
                Text("• Penarikan membutuhkan integrasi pembayaran.")
                Text("• Reward membutuhkan kontrol server.")
            }

            Text(
                "Dashboard ini hanya tampilan demo, " +
                "belum memiliki keamanan admin sungguhan."
            )
        }
    }
}
