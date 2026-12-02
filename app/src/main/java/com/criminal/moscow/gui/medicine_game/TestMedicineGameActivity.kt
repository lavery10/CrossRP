package com.criminal.moscow.gui.medicine_game

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.criminal.moscow.databinding.MedicineGameBinding

class TestMedicineGameActivity : AppCompatActivity() {

    private lateinit var binding: MedicineGameBinding
    private lateinit var game: MedicineGame

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = MedicineGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // создаём игру — она сама внутри сделает startNewGame()
        game = MedicineGame(this, binding)
    }

    override fun onDestroy() {
        game.destroy()
        super.onDestroy()
    }
}
