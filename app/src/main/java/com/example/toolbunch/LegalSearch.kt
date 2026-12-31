package com.example.toolbunch

import android.content.Context
import androidx.compose.material3.* // Import ALL Material 3 components
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.FileOutputStream
import java.io.InputStream


@Composable
fun LegalSearch() {
    val context = LocalContext.current
    var dbHelper: DbHelper? = null
    var dbError by remember { mutableStateOf(false) }

    dbHelper = remember { DbHelper(context) }

    var searchText by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<SearchResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var selectedTable by remember { mutableStateOf("IPC") }
    var selectedSection by remember { mutableStateOf("All Sections") }
    var sectionOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var currentPage by remember { mutableIntStateOf(0) }
    var resultCount by remember { mutableIntStateOf(0) }
    val pageSize = 5

    val tableOptions = listOf("IPC", "CRPC", "CPC", "MVA", "IDA", "HMA", "IEA", "NIA")

    LaunchedEffect(selectedTable) {
        currentPage = 0
        selectedSection = "All Sections"
        scope.launch(Dispatchers.IO) {
            try {
                sectionOptions = dbHelper.getSections(selectedTable)
                dbError = false
            } catch (exception: Exception) {
                dbError = true
                sectionOptions = emptyList()
            }
        }
    }

    LaunchedEffect(searchText, selectedTable, selectedSection, currentPage) {
        if ((searchText.isNotBlank() || selectedSection != "All Sections") && !dbError) {
            isLoading = true
            scope.launch(Dispatchers.IO) {
                try {
                    val page = dbHelper.searchTextPage(
                        searchText,
                        selectedTable,
                        selectedSection,
                        currentPage,
                        pageSize
                    )
                    searchResults = page.results
                    resultCount = page.totalCount
                    dbError = false
                } catch (exception: Exception) {
                    dbError = true
                    searchResults = emptyList()
                    resultCount = 0
                } finally {
                    isLoading = false
                }
            }
        } else {
            searchResults = emptyList()
            resultCount = 0
        }
    }

    LegalSearchContent(
        searchText = searchText,
        onSearchTextChanged = { searchText = it; currentPage = 0 },
        searchResults = searchResults,
        isLoading = isLoading,
        dbError = dbError,
        selectedTable = selectedTable,
        onTableSelected = { selectedTable = it; currentPage = 0 },
        tableOptions = tableOptions,
        selectedSection = selectedSection,
        sectionOptions = sectionOptions,
        onSectionSelected = { selectedSection = it; currentPage = 0 },
        currentPage = currentPage,
        resultCount = resultCount,
        pageSize = pageSize,
        onPreviousPage = { if (currentPage > 0) currentPage-- },
        onNextPage = { currentPage++ }
    )
}

@Composable
fun LegalSearchContent(
    searchText: String,
    onSearchTextChanged: (String) -> Unit,
    searchResults: List<SearchResult>,
    isLoading: Boolean,
    dbError: Boolean,
    selectedTable: String,
    onTableSelected: (String) -> Unit,
    tableOptions: List<String>,
    selectedSection: String,
    sectionOptions: List<String>,
    onSectionSelected: (String) -> Unit,
    currentPage: Int,
    resultCount: Int,
    pageSize: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val sectionNames = mapOf(
        "IPC" to "Indian Penal Code",
        "CRPC" to "Criminal Procedure",
        "CPC" to "Civil Procedure",
        "MVA" to "Motor Vehicles",
        "IDA" to "Industrial Disputes",
        "HMA" to "Hindu Marriage",
        "IEA" to "Indian Evidence",
        "NIA" to "Negotiable Instruments"
    )

    AppScreenLayout(
        title = "Legal Search",
        accentColor = Color(0xFF328B66)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            var expanded by remember { mutableStateOf(false) }
            var sectionExpanded by remember { mutableStateOf(false) }
            var sectionMenuSearch by remember { mutableStateOf("") }
            var sectionMenuPage by remember { mutableIntStateOf(0) }
            val sectionMenuPageSize = 20

            val availableSections = listOf("All Sections").plus(sectionOptions).distinct()
            val filteredSections = availableSections.filter {
                it == "All Sections" || it.contains(sectionMenuSearch.trim(), ignoreCase = true)
            }
            val sectionMenuPageCount =
                if (filteredSections.isEmpty()) 1
                else (filteredSections.size + sectionMenuPageSize - 1) / sectionMenuPageSize
            val safeSectionMenuPage = sectionMenuPage.coerceIn(0, sectionMenuPageCount - 1)
            val sectionMenuStart = safeSectionMenuPage * sectionMenuPageSize
            val pagedSections = filteredSections.drop(sectionMenuStart).take(sectionMenuPageSize)

            LaunchedEffect(sectionOptions) {
                sectionMenuSearch = ""
                sectionMenuPage = 0
            }

            OutlinedTextField(
                readOnly = true,
                value = selectedTable,
                onValueChange = {},
                label = { Text("Selected Act") },
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select legal section")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black)
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    offset = DpOffset(x = 0.dp, y = 4.dp),
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    tableOptions.forEach { option ->
                        DropdownMenuItem(
                            leadingIcon = {
                                RadioButton(
                                    selected = option == selectedTable,
                                    onClick = null
                                )
                            },
                            text = {
                                Column {
                                    Text(option, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    Text(sectionNames[option] ?: option, style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            onClick = {
                                onTableSelected(option)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Quick Acts",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF328B66)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tableOptions) { option ->
                    FilterChip(
                        selected = option == selectedTable,
                        onClick = { onTableSelected(option) },
                        label = { Text(option) }
                    )
                }
            }

            OutlinedTextField(
                readOnly = true,
                value = selectedSection,
                onValueChange = {},
                label = { Text("Section") },
                trailingIcon = {
                    IconButton(onClick = { sectionExpanded = true }) {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select section")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { sectionExpanded = true },
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black)
            )

            DropdownMenu(
                expanded = sectionExpanded,
                onDismissRequest = { sectionExpanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .heightIn(max = 420.dp)
            ) {
                OutlinedTextField(
                    value = sectionMenuSearch,
                    onValueChange = {
                        sectionMenuSearch = it
                        sectionMenuPage = 0
                    },
                    label = { Text("Find section") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                pagedSections.forEach { section ->
                    DropdownMenuItem(
                        leadingIcon = {
                            RadioButton(
                                selected = section == selectedSection,
                                onClick = null
                            )
                        },
                        text = { Text(if (section == "All Sections") section else "Section $section") },
                        onClick = {
                            onSectionSelected(section)
                            sectionExpanded = false
                        }
                    )
                }

                if (pagedSections.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No matching sections") },
                        onClick = {}
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { sectionMenuPage-- },
                        enabled = safeSectionMenuPage > 0
                    ) { Text("Previous") }

                    Text(
                        text = "${safeSectionMenuPage + 1}/$sectionMenuPageCount",
                        style = MaterialTheme.typography.labelMedium
                    )

                    TextButton(
                        onClick = { sectionMenuPage++ },
                        enabled = safeSectionMenuPage + 1 < sectionMenuPageCount
                    ) { Text("Next") }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchTextChanged,
                label = { Text("Search ${sectionNames[selectedTable] ?: selectedTable}") },
                placeholder = { Text("Section, title, or keywords") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black),
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { onSearchTextChanged("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (dbError) {
                Text(
                    "Error loading database. Search is unavailable.",
                    color = MaterialTheme.colorScheme.error
                )
            } else if (isLoading) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (searchText.isBlank() && selectedSection == "All Sections") {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Search $selectedTable", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Enter a section number or keyword",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (searchResults.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No results found", style = MaterialTheme.typography.titleMedium)
                    Text("Try another keyword in $selectedTable")
                }
            } else {
                Text(
                    text = "${resultCount} match${if (resultCount == 1) "" else "es"} • Page ${currentPage + 1}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(searchResults) { result ->
                        SearchResultItem(result)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (resultCount > pageSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onPreviousPage,
                        enabled = currentPage > 0,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (currentPage > 0) Color(0xFF328B66) else Color.Gray
                        )
                    ) {
                        Text("Previous")
                    }

                    Text(
                        text = "Page ${currentPage + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = onNextPage,
                        enabled = (currentPage + 1) * pageSize < resultCount,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if ((currentPage + 1) * pageSize < resultCount) Color(0xFF328B66) else Color.Gray
                        )
                    ) {
                        Text("Next")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}





@Composable
fun SearchResultItem(result: SearchResult) {
    var isExpanded by remember { mutableStateOf(false) }
    val sectionTitle = result.sectionTitle.replace("\n\n", "")
    val sectionDesc = result.sectionDesc.replace("\n\n", "")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFD5C8)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Section ${result.section}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF328B66)
                    )
                    Text(
                        sectionTitle,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isExpanded) sectionDesc else {
                    if (sectionDesc.length > 100) sectionDesc.substring(0, 100) + "..." else sectionDesc
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
class DbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "IndiaLaw.db"
        const val DATABASE_VERSION = 1

        const val COLUMN_SECTION = "section"
        const val COLUMN_SECTION_TITLE = "section_title"
        const val COLUMN_SECTION_DESC = "section_desc"
    }

    init {
        try {
            copyDatabase(context)
        } catch (e: IOException) {
            throw IllegalStateException("Error copying database: ${e.message}")
        }
    }

    private fun copyDatabase(context: Context) {
        val dbFile = context.getDatabasePath(DATABASE_NAME)
        if (dbFile.exists()) {
            return
        }

        try {
            val inputStream: InputStream = context.assets.open(DATABASE_NAME)
            val outputStream = FileOutputStream(dbFile)

            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream.read(buffer).also { length = it } > 0) {
                outputStream.write(buffer, 0, length)
            }

            outputStream.flush()
            outputStream.close()
            inputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Error copying database", Toast.LENGTH_SHORT).show()
            throw e
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Leave empty if the database file is already created and populated in assets.
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Handle upgrades if needed.  If your table structure changes, handle it here.
    }

    fun searchText(searchText: String, tableName: String): List<SearchResult> =
        searchText(searchText, tableName, "All Sections")

    fun searchText(searchText: String, tableName: String, selectedSection: String): List<SearchResult> {
        val results = mutableListOf<SearchResult>()
        val db = readableDatabase

        try {
            val keywords = searchText.trim().split("\\s+".toRegex())
            val whereClause = StringBuilder()
            val selectionArgs = mutableListOf<String>()

            keywords.forEach { keyword ->
                if (whereClause.isNotEmpty()) {
                    whereClause.append(" OR ")
                }
                whereClause.append("$COLUMN_SECTION_TITLE LIKE ? OR $COLUMN_SECTION_DESC LIKE ? OR $COLUMN_SECTION LIKE ?")
                selectionArgs.add("%$keyword%")
                selectionArgs.add("%$keyword%")
                selectionArgs.add("%$keyword%")
            }

            if (selectedSection != "All Sections") {
                if (whereClause.isNotEmpty()) {
                    whereClause.append(" AND ")
                }
                whereClause.append("$COLUMN_SECTION = ?")
                selectionArgs.add(selectedSection)
            }

            val cursor: Cursor? = db.query(
                tableName,
                arrayOf(COLUMN_SECTION, COLUMN_SECTION_TITLE, COLUMN_SECTION_DESC),
                whereClause.toString(),
                selectionArgs.toTypedArray(),
                null,
                null,
                null
            )

            cursor?.use {
                while (it.moveToNext()) {
                    val section = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION))
                    val sectionTitle = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION_TITLE))
                    val sectionDesc = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION_DESC))

                    val searchResult = SearchResult(section, sectionTitle, sectionDesc)
                    val score = calculateRelevance(sectionTitle, sectionDesc, section, keywords, searchText)
                    searchResult.relevance = score
                    results.add(searchResult)
                }
            }

            results.sortByDescending { it.relevance }

        } catch (e: Exception) {
            println("Error searching: ${e.message}")
            return emptyList()
        } finally {
            db.close()
        }

        return results
    }

    private fun calculateRelevance(
        title: String,
        description: String,
        section: String,
        keywords: List<String>,
        searchText: String
    ): Int {
        var score = 0
        keywords.forEach { keyword ->
            if (title.contains(keyword, ignoreCase = true)) {
                score += 2
            }
            if (description.contains(keyword, ignoreCase = true)) {
                score += 1
            }
            if (section.contains(searchText, ignoreCase = true)) {
                score += 10
            }
        }
        return score
    }

    fun getSections(tableName: String): List<String> {
        val sections = mutableListOf<String>()
        val db = readableDatabase
        try {
            val cursor = db.rawQuery(
                "SELECT DISTINCT $COLUMN_SECTION FROM $tableName WHERE $COLUMN_SECTION IS NOT NULL AND $COLUMN_SECTION != '' ORDER BY $COLUMN_SECTION",
                null
            )
            cursor.use {
                while (it.moveToNext()) {
                    val section = it.getString(0).trim()
                    if (section.isNotEmpty()) sections.add(section)
                }
            }
        } finally {
            db.close()
        }
        return sections
    }

    fun searchTextPage(
        searchText: String,
        tableName: String,
        selectedSection: String,
        page: Int,
        pageSize: Int
    ): SearchPage {
        val results = mutableListOf<SearchResult>()
        val db = readableDatabase
        val safePage = page.coerceAtLeast(0)
        val safeSize = pageSize.coerceAtLeast(1)
        val offset = safePage * safeSize

        try {
            val clauses = mutableListOf<String>()
            val args = mutableListOf<String>()

            if (searchText.trim().isNotEmpty()) {
                val keywords = searchText.trim().split("\\s+".toRegex())
                val keywordClauses = keywords.map {
                    "($COLUMN_SECTION_TITLE LIKE ? OR $COLUMN_SECTION_DESC LIKE ? OR $COLUMN_SECTION LIKE ?)"
                }
                clauses += keywordClauses.joinToString(" AND ")
                keywords.forEach { keyword ->
                    args += "%$keyword%"
                    args += "%$keyword%"
                    args += "%$keyword%"
                }
            }

            if (selectedSection != "All Sections") {
                clauses += "$COLUMN_SECTION = ?"
                args += selectedSection
            }

            val whereClause = clauses.joinToString(" AND ")

            val count = db.rawQuery(
                "SELECT COUNT(*) FROM $tableName" +
                    if (whereClause.isNotEmpty()) " WHERE $whereClause" else "",
                args.toTypedArray()
            ).use { countCursor ->
                if (countCursor.moveToFirst()) countCursor.getInt(0) else 0
            }

            val cursor = db.query(
                tableName,
                arrayOf(COLUMN_SECTION, COLUMN_SECTION_TITLE, COLUMN_SECTION_DESC),
                whereClause.ifEmpty { null },
                if (args.isEmpty()) null else args.toTypedArray(),
                null,
                null,
                "$COLUMN_SECTION ASC",
                "$safeSize OFFSET $offset"
            )

            cursor.use {
                while (it.moveToNext()) {
                    val section = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION))
                    val title = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION_TITLE))
                    val desc = it.getString(it.getColumnIndexOrThrow(COLUMN_SECTION_DESC))
                    results += SearchResult(section, title, desc)
                }
            }

            return SearchPage(results, count)
        } finally {
            db.close()
        }
    }
}

data class SearchResult(
    val section: String,
    var sectionTitle: String,
    var sectionDesc: String,
    var relevance: Int = 0
)

data class SearchPage(
    val results: List<SearchResult>,
    val totalCount: Int
)