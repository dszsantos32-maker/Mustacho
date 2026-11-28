package com.example.mustacho

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mustacho.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: WeightDbHelper
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = WeightDbHelper(this)
        adapter = HistoryAdapter { entry -> showEntryOptionsDialog(entry) }

        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        binding.btnHeight.setOnClickListener { showHeightDialog() }
        binding.fabAddWeight.setOnClickListener { showWeightDialog(existing = null) }

        refreshAll()
    }

    private fun refreshAll() {
        val heightCm = dbHelper.getFixedHeightCm()
        val entries = dbHelper.getAllEntriesDesc()
        val stats = WeightCalculator.computeStats(entries, heightCm)

        binding.btnHeight.text = if (heightCm != null) {
            String.format(Locale.US, "Estatura: %.1f cm", heightCm)
        } else {
            "Poner estatura"
        }

        binding.tvStatsSummary.text = buildStatsText(stats, heightCm)
        adapter.submitEntries(entries)
    }

    private fun buildStatsText(stats: WeightStats, heightCm: Double?): String {
        if (stats.count == 0) {
            val heightHint = if (heightCm == null) {
                "Configura tu estatura y agrega tu primer peso con +."
            } else {
                "Agrega tu primer peso con + para ver estadísticas."
            }
            return heightHint
        }

        val bmiText = stats.bmi?.let { String.format(Locale.US, "%.1f", it) }
            ?: "Configura estatura"
        val minText = stats.minWeightKg?.let { String.format(Locale.US, "%.2f kg", it) } ?: "--"
        val maxText = stats.maxWeightKg?.let { String.format(Locale.US, "%.2f kg", it) } ?: "--"
        val meanText = stats.meanWeightKg?.let { String.format(Locale.US, "%.2f kg", it) } ?: "--"
        val medianText = stats.medianWeightKg?.let { String.format(Locale.US, "%.2f kg", it) } ?: "--"
        val modeText = stats.modeRoundedKg?.let { String.format(Locale.US, "%.1f kg", it) } ?: "Sin moda"
        val target22Text = stats.targetWeightAtBmi22?.let {
            String.format(Locale.US, "%.1f kg", it)
        } ?: "--"

        return buildString {
            append("IMC (último peso): $bmiText\n")
            append("Mínimo: $minText  |  Máximo: $maxText\n")
            append("Media: $meanText  |  Mediana: $medianText\n")
            append("Moda (~0.1 kg): $modeText  |  Ref. IMC 22: $target22Text")
        }
    }

    private fun showHeightDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ej. 170.0"
            dbHelper.getFixedHeightCm()?.let { setText(it.toString()) }
        }

        AlertDialog.Builder(this)
            .setTitle("Estatura fija (cm)")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val cm = input.text.toString().replace(',', '.').toDoubleOrNull()
                if (cm != null && cm in 80.0..250.0) {
                    dbHelper.saveFixedHeightCm(cm)
                    refreshAll()
                } else {
                    Toast.makeText(this, "Ingresa una estatura válida en cm", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showWeightDialog(existing: WeightEntry?) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Ej. 59.20"
            existing?.let { setText(String.format(Locale.US, "%.2f", it.weightKg)) }
        }

        val title = if (existing == null) "Registrar peso (kg)" else "Editar peso (kg)"
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val kg = input.text.toString().replace(',', '.').toDoubleOrNull()
                if (kg != null && kg in 15.0..300.0) {
                    if (existing == null) {
                        dbHelper.insertEntry(kg)
                    } else {
                        dbHelper.updateEntry(existing.copy(weightKg = kg))
                    }
                    refreshAll()
                } else {
                    Toast.makeText(this, "Ingresa un peso válido en kg", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showEntryOptionsDialog(entry: WeightEntry) {
        val options = arrayOf("Editar", "Eliminar")
        AlertDialog.Builder(this)
            .setTitle(String.format(Locale.US, "Medición: %.2f kg", entry.weightKg))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showWeightDialog(entry)
                    1 -> {
                        dbHelper.deleteEntry(entry.id)
                        refreshAll()
                    }
                }
            }
            .show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
