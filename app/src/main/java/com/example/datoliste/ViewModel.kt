package com.example.datoliste

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CheeseViewModel : ViewModel() {

    private val _cheeses = MutableLiveData<List<Cheese>>(emptyList())
    val cheeses: LiveData<List<Cheese>> = _cheeses

    fun removeItem(cheese: Cheese) {
        val currentList = _cheeses.value ?: return
        _cheeses.value = currentList.filter { it.id != cheese.id }
    }

    fun addItem(cheese: Cheese){
        val currentList = _cheeses.value.orEmpty() + cheese
        // Sort by expiration date, soonest first
        _cheeses.value = currentList.sortedBy { it.date }
    }
}