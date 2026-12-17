package com.example.fieldvisits.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fieldvisits.data.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class VisitFormViewModel @Inject constructor(
    private val repository: VisitRepository) : ViewModel() {

    fun save(shop: String,
             outcome: String,
             note: String,
             onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.addVisit(shop, outcome, note)
            onSaved()
        }
    }
}
