package com.example.ternak.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternak.AplikasiTernak
import com.example.ternak.uicontroller.viewmodel.DetailViewModel
import com.example.ternak.uicontroller.viewmodel.EditViewModel
import com.example.ternak.uicontroller.viewmodel.EntryViewModel
import com.example.ternak.uicontroller.viewmodel.HomeViewModel
import com.example.ternak.uicontroller.viewmodel.LoginViewModel
import com.example.ternak.uicontroller.viewmodel.RegisterViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                aplikasiTernak().container.repositoryDataTernak,
                aplikasiTernak().container.sessionManager
            )
        }
        initializer {
            RegisterViewModel(
                aplikasiTernak().container.repositoryDataTernak
            )
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryDataTernak,
                aplikasiTernak().container.sessionManager
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryDataTernak)
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoryDataTernak
            )
        }
        initializer {
            EditViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoryDataTernak
            )
        }
    }
}

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)