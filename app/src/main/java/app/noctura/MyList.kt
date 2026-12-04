// „Lista mea” pentru toată aplicația: o citim la alegerea profilului și la
// revenirea în aplicație, iar butonul de pe pagina titlului o schimbă. Acasă,
// pagina titlului și pagina listei arată aceeași stare, deci se schimbă deodată.
package app.noctura

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.myList
import uniffi.noctura_mobile.setInMyList
import uniffi.noctura_mobile.syncNow

class MyList {
    var cards by mutableStateOf<List<Card>>(emptyList())

    fun has(card: Card) = cards.any { it.id == card.id }
}

suspend fun loadMyList(list: MyList) {
    list.cards = withContext(Dispatchers.IO) { myList() }
}

/// Pune sau scoate titlul, apoi îl trimite la server, ca schimbarea să apară și pe calculator.
suspend fun flipMyList(list: MyList, card: Card) {
    val on = !list.has(card)
    withContext(Dispatchers.IO) { setInMyList(card, on) }
    loadMyList(list)
    withContext(Dispatchers.IO) { syncNow() }
}
