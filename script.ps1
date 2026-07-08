 = Get-ChildItem -Path c:\Users\Ayushi\Nexora\app\src\main\java\com\example\nexora -Recurse -Filter *.kt
foreach ( in ) {
     = Get-Content .FullName -Raw
     =  -replace 'import com\.example\.nexora\.core\.theme\.Nexora(Primary|Secondary|OnBackground|Surface|OnSurface|Glass|Hint|OnPrimary).*(\r?\n)', '' 
                           -replace '\bNexoraPrimaryVariant\b', 'MaterialTheme.colorScheme.primaryContainer' 
                           -replace '\bNexoraPrimary\b', 'MaterialTheme.colorScheme.primary' 
                           -replace '\bNexoraSecondary\b', 'MaterialTheme.colorScheme.secondary' 
                           -replace '\bNexoraOnBackground\b', 'MaterialTheme.colorScheme.onBackground' 
                           -replace '\bNexoraSurface\b', 'MaterialTheme.colorScheme.surface' 
                           -replace '\bNexoraOnSurface\b', 'MaterialTheme.colorScheme.onSurface' 
                           -replace '\bNexoraGlassBorder\b', 'MaterialTheme.colorScheme.outlineVariant' 
                           -replace '\bNexoraGlass\b', 'MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)' 
                           -replace '\bNexoraHint\b', 'MaterialTheme.colorScheme.onSurfaceVariant' 
                           -replace 'Color\.White', 'MaterialTheme.colorScheme.onPrimary' 
                           -replace 'Color\.Black', 'MaterialTheme.colorScheme.onBackground'
                           
    if ( -notmatch 'import androidx\.compose\.material3\.MaterialTheme' -and  -match 'MaterialTheme') {
         =  -replace 'import androidx\.compose\.runtime\.Composable', "import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable"
    }
    Set-Content -Path .FullName -Value  -NoNewline
}
