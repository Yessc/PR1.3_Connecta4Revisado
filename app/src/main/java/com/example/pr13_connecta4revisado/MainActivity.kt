package com.example.pr13_connecta4revisado


import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TableLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ImageView
import android.widget.Button
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
class MainActivity : AppCompatActivity() {

    private val rows = 6
    private val cols = 7
    private lateinit var tableLayout: TableLayout
    private lateinit var buttonRow: LinearLayout
    private lateinit var tvTurn: TextView
    private lateinit var btnRestart: Button

    private var board = Array(rows) { arrayOfNulls<ImageView>(cols) }
    private var currentPlayer = true // true = rojo, false = azul

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tableLayout = findViewById(R.id.tableLayout)
        buttonRow = findViewById(R.id.buttonRow)
        tvTurn = findViewById(R.id.tvTurn)
        btnRestart = findViewById(R.id.btnRestart)

        setupButtons()
        setupBoard()

        btnRestart.setOnClickListener {
            resetGame()
        }
    }

    private fun setupButtons() {
        for (col in 0 until cols) {
            val btn = Button(this)
            btn.text = "↓"
            btn.layoutParams = LinearLayout.LayoutParams(120, LinearLayout.LayoutParams.WRAP_CONTENT)
            btn.setOnClickListener { dropChip(col) }
            buttonRow.addView(btn)
        }
    }

    private fun setupBoard() {
        tableLayout.removeAllViews()
        for (r in 0 until rows) {
            val tableRow = TableRow(this)
            for (c in 0 until cols) {
                val cell = ImageView(this)
                cell.setImageResource(R.drawable.ficha_empty)
                val params = TableRow.LayoutParams(120, 120)
                params.setMargins(5, 5, 5, 5)
                cell.layoutParams = params
                board[r][c] = cell
                tableRow.addView(cell)
            }
            tableLayout.addView(tableRow)
        }
    }

    private fun dropChip(col: Int) {
        for (r in rows - 1 downTo 0) {
            if (board[r][col]?.drawable?.constantState ==
                resources.getDrawable(R.drawable.ficha_empty).constantState
            ) {
                val drawableRes = if (currentPlayer) R.drawable.ficha_roja else R.drawable.ficha_azul
                animateDrop(board[r][col]!!, drawableRes)
                // Comprobar ganador
                if (checkWinner(r, col)) {
                    val winner = if (currentPlayer) "Rojo" else "Azul"
                    Toast.makeText(this, "¡Gana $winner!", Toast.LENGTH_LONG).show()
                    disableButtons()
                } else {
                    // Alternar jugador y actualizar turno
                    currentPlayer = !currentPlayer
                    tvTurn.text = "Turno: " + if (currentPlayer) "Rojo" else "Azul"
                }
                break
            }
        }
    }

    private fun animateDrop(cell: ImageView, drawableRes: Int) {
        val startY = -500f
        cell.translationY = startY
        cell.setImageResource(drawableRes)
        cell.animate()
            .translationY(0f)
            .setDuration(300)
            .start()
    }

    private fun disableButtons() {
        for (i in 0 until buttonRow.childCount) {
            buttonRow.getChildAt(i).isEnabled = false
        }
    }

    private fun resetGame() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                board[r][c]?.setImageResource(R.drawable.ficha_empty)
            }
        }
        currentPlayer = true
        tvTurn.text = "Turno: Rojo"
        for (i in 0 until buttonRow.childCount) {
            buttonRow.getChildAt(i).isEnabled = true
        }
    }

    private fun checkWinner(row: Int, col: Int): Boolean {
        val color = board[row][col]?.drawable?.constantState ?: return false
        val directions = listOf(Pair(0,1), Pair(1,0), Pair(1,1), Pair(1,-1))
        for ((dr, dc) in directions) {
            var count = 1
            var r = row + dr
            var c = col + dc
            while (r in 0 until rows && c in 0 until cols &&
                board[r][c]?.drawable?.constantState == color) {
                count++
                r += dr
                c += dc
            }
            r = row - dr
            c = col - dc
            while (r in 0 until rows && c in 0 until cols &&
                board[r][c]?.drawable?.constantState == color) {
                count++
                r -= dr
                c -= dc
            }
            if (count >= 4) return true
        }
        return false
    }
}
