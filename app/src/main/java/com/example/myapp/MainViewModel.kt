package com.example.myapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {

    private val _counter = MutableLiveData(0)
    val counter: LiveData<Int> = _counter

    private val _message = MutableLiveData("")
    val message: LiveData<String> = _message

    fun increment() {
        _counter.value = (_counter.value ?: 0) + 1
    }

    fun decrement() {
        val current = _counter.value ?: 0
        if (current > 0) {
            _counter.value = current - 1
        } else {
            _message.value = "Counter cannot go below zero!"
            _message.value = ""
        }
    }

    fun reset() {
        _counter.value = 0
        _message.value = "Counter has been reset."
        _message.value = ""
    }
}
