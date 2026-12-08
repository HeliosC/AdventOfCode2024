import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.DocumentReadyState
import org.w3c.dom.Element
import org.w3c.dom.LOADING
import kotlin.js.json

// 1. Déclaration de l'API externe Desmos pour Kotlin
external object Desmos {
    fun GraphingCalculator(element: Element, options: dynamic = definedExternally): Calculator
    object Colors {
        val RED: String
        val BLUE: String
        val BLACK: String
    }
}

external interface Calculator {
    fun setExpression(expression: dynamic)
}

// 2. Point d'entrée de l'application
fun main() {
    // Si le DOM est encore en cours de chargement, on attend DOMContentLoaded
    if (document.readyState == DocumentReadyState.LOADING) {
        document.addEventListener("DOMContentLoaded", { initApp() })
    } else {
        // Sinon, tout est déjà chargé, on lance directement
        initApp()
    }
}

fun initApp() {
    val elt = document.getElementById("calculator")
        ?: throw IllegalStateException("Élément #calculator introuvable")

    // Vérification de sécurité pour s'assurer que window.Desmos existe
    if (js("typeof Desmos === 'undefined'") as Boolean) {
        console.error("Erreur : Le script Desmos n'a pas pu être chargé. Vérifiez votre index.html ou votre connexion.")
        return
    }

    val calculator = Desmos.GraphingCalculator(elt, json(
        "expressions" to true,
        "settingsMenu" to false
    ))

    appliquerRegleMilieu(calculator)
}

/*fun main() {
    window.onload = {
        val elt = document.getElementById("calculator")
            ?: throw IllegalStateException("Élément #calculator introuvable")

        // Initialisation de la calculatrice
        val calculator = Desmos.GraphingCalculator(elt, json(
            "expressions" to true,
            "settingsMenu" to false
        ))

        // Application de la règle géométrique
        appliquerRegleMilieu(calculator)
    }
}*/

// 3. Fonction dédiée à la règle "A est le milieu de BC"
fun appliquerRegleMilieu(calculator: Calculator) {
    // Point B (déplaçable sur le graphique)
    calculator.setExpression(
        json(
            "id" to "pointB",
            "latex" to "B = (-2, 1)",
            "label" to "B",
            "showLabel" to true,
            "color" to Desmos.Colors.BLUE
        )
    )
}
