package com.example.rigplanner_finalproject.view.file

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rigplanner_finalproject.modeldata.IsiBerkas
import com.example.rigplanner_finalproject.view.KontenStatus
import com.example.rigplanner_finalproject.view.RigTopAppBar
import com.example.rigplanner_finalproject.viewmodel.PenyediaViewModel
import com.example.rigplanner_finalproject.viewmodel.file.BacaFileViewModel

// REQ-71: CSV sebagai tabel yang dapat digulir, TXT sebagai teks yang dapat digulir
@Composable
fun HalamanBacaFile(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BacaFileViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = { RigTopAppBar(title = viewModel.namaBerkas, canNavigateBack = true, navigateUp = navigateBack) }
    ) { innerPadding ->
        KontenStatus(viewModel.statusUi, onCobaLagi = viewModel::loadIsi, modifier = Modifier.padding(innerPadding)) { isi ->
            val gulir = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState())
                .padding(16.dp)

            when (isi) {
                is IsiBerkas.Teks -> Text(isi.isi, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, modifier = gulir)
                is IsiBerkas.Tabel -> Column(modifier = gulir) {
                    isi.baris.forEachIndexed { indeks, baris ->
                        Row {
                            baris.forEach { sel ->
                                Text(
                                    sel,
                                    fontWeight = if (indeks == 0) FontWeight.Bold else FontWeight.Normal,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier
                                        .width(140.dp)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
