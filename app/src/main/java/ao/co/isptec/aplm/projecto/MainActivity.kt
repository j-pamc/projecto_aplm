package ao.co.isptec.aplm.projecto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ao.co.isptec.aplm.projecto.ui.RootNavGraph
import ao.co.isptec.aplm.projecto.ui.theme.ProjectoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectoTheme {
                RootNavGraph()
            }
        }
    }
}
