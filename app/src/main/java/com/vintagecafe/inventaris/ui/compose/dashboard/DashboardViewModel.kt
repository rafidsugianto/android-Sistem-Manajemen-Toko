package com.vintagecafe.inventaris.ui.compose.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import com.vintagecafe.inventaris.ui.BarangItem
import com.vintagecafe.inventaris.ui.DayBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DashboardState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val username: String = "",
    val role: String = "",
    val totalJenisBarang: Int = 0,
    val totalUnit: Int = 0,
    val menipis: Int = 0,
    val masuk7Hari: Int = 0,
    val keluar7Hari: Int = 0,
    val chartData: List<DayBar> = emptyList(),
    val lowStockItems: List<BarangItem> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    
    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        val token = sessionManager.token()
        val username = sessionManager.username()
        val role = sessionManager.role()
        
        _uiState.value = _uiState.value.copy(
            isLoading = true, 
            error = null,
            username = username,
            role = role
        )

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

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    GraphqlClient.execute(query, null, token)
                }
                
                val arr = data.optJSONArray("getBarang") ?: JSONArray()
                var totalUnit = 0
                var menipis = 0
                val lowStockList = mutableListOf<BarangItem>()
                
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val stok = o.optInt("stok_saat_ini", 0)
                    totalUnit += stok
                    if (stok <= 5) {
                        menipis++
                        lowStockList.add(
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
                }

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

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    totalJenisBarang = arr.length(),
                    totalUnit = totalUnit,
                    menipis = menipis,
                    masuk7Hari = sumM7,
                    keluar7Hari = sumK7,
                    chartData = bars,
                    lowStockItems = lowStockList
                )
            } catch (e: Exception) {
                val msg = e.message ?: ""
                if (msg.contains("Token", ignoreCase = true) || msg.contains("login", ignoreCase = true)) {
                    sessionManager.clear()
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Gagal memuat: ${e.message}"
                )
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
    
    fun logout() {
        sessionManager.clear()
    }
}
