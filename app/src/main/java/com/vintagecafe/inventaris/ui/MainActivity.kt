package com.vintagecafe.inventaris.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.vintagecafe.inventaris.R
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import com.vintagecafe.inventaris.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager
    private val adapter = BarangAdapter()
    private var allItems: List<BarangItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (!session.isLoggedIn()) {
            logout()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uname = session.username()
        val role = session.role()
        binding.tvUserInfo.text = "$uname · $role"
        binding.tvAvatar.text = uname.take(2).uppercase(Locale.getDefault()).ifEmpty { "VC" }

        binding.rvBarang.layoutManager = LinearLayoutManager(this)
        binding.rvBarang.adapter = adapter

        binding.btnRefresh.setOnClickListener { loadDashboardAndBarang() }
        binding.btnLogout.setOnClickListener { logout() }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val showDash = item.itemId == R.id.nav_dashboard
            binding.tabDashboard.visibility = if (showDash) View.VISIBLE else View.GONE
            binding.tabBarang.visibility = if (showDash) View.GONE else View.VISIBLE
            true
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadDashboardAndBarang()
    }

    private fun loadDashboardAndBarang() {
        binding.tvStatus.text = "Mengambil data dari backend..."
        val query = """
            query {
                getBarang {
                    id kode_barang nama_barang kategori satuan stok_saat_ini
                }
                getTransaksiMasuk {
                    id tanggal details { qty }
                }
                getTransaksiKeluar {
                    id tanggal details { qty }
                }
            }
        """.trimIndent()

        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    GraphqlClient.execute(query, null, session.token())
                }
                val arr = data.optJSONArray("getBarang") ?: JSONArray()
                val list = mutableListOf<BarangItem>()
                var totalUnit = 0
                var menipis = 0
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val stok = o.optInt("stok_saat_ini", 0)
                    totalUnit += stok
                    if (stok <= 5) menipis++
                    list.add(
                        BarangItem(
                            id = o.optString("id"),
                            kode = o.optString("kode_barang"),
                            nama = o.optString("nama_barang"),
                            kategori = o.optString("kategori", "Lainnya"),
                            satuan = o.optString("satuan", "unit"),
                            stok = stok
                        )
                    )
                }
                allItems = list
                filterList(binding.etSearch.text?.toString().orEmpty())

                binding.tvKpiJenis.text = list.size.toString()
                binding.tvKpiTotalUnit.text = "$totalUnit unit di gudang"
                binding.tvKpiMenipis.text = menipis.toString()

                val masukMap = sumByDate(data.optJSONArray("getTransaksiMasuk"))
                val keluarMap = sumByDate(data.optJSONArray("getTransaksiKeluar"))

                val ymdFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val dayFmt = SimpleDateFormat("EEE", Locale("id", "ID"))
                val bars = mutableListOf<DayBar>()
                var sumM7 = 0
                var sumK7 = 0
                for (offset in 6 downTo 0) {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.DAY_OF_YEAR, -offset)
                    val key = ymdFmt.format(cal.time)
                    val m = masukMap[key] ?: 0
                    val k = keluarMap[key] ?: 0
                    sumM7 += m
                    sumK7 += k
                    bars.add(DayBar(dayFmt.format(cal.time).take(3), m, k))
                }
                binding.tvKpiMasuk.text = "$sumM7 unit"
                binding.tvKpiKeluar.text = "$sumK7 unit"
                binding.barChart.setData(bars)
            } catch (e: Exception) {
                binding.tvStatus.text = "Gagal memuat: ${e.message}"
            }
        }
    }

    private fun sumByDate(arr: JSONArray?): Map<String, Int> {
        val map = mutableMapOf<String, Int>()
        if (arr == null) return map
        for (i in 0 until arr.length()) {
            val t = arr.getJSONObject(i)
            val tgl = t.optString("tanggal").take(10)
            val details = t.optJSONArray("details") ?: continue
            var sum = 0
            for (j in 0 until details.length()) {
                sum += details.getJSONObject(j).optInt("qty", 0)
            }
            if (tgl.isNotEmpty()) map[tgl] = (map[tgl] ?: 0) + sum
        }
        return map
    }

    private fun filterList(query: String) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter {
                it.nama.lowercase().contains(q) ||
                    it.kode.lowercase().contains(q) ||
                    it.kategori.lowercase().contains(q)
            }
        }
        adapter.submit(filtered)
        binding.tvStatus.text = "Menampilkan ${filtered.size} dari ${allItems.size} barang"
    }

    private fun logout() {
        session.clear()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
