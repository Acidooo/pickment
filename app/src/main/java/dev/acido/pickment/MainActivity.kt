package dev.acido.pickment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.acido.pickment.editor.EditorScreen
import dev.acido.pickment.editor.EditorViewModel

class MainActivity : ComponentActivity() {
    private val editor: EditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { EditorScreen(editor) }
    }

    override fun onResume() {
        super.onResume()
        // The permission is granted from outside (ADB/Shizuku), so pick it up when the user returns.
        editor.refreshPermission()
    }
}
