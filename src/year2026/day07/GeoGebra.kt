package year2026.day07

// Prérequis : pointer vers le dossier d'installation de GeoGebra Classic 5
//@file:DependsOn("/chemin/vers/geogebra5/geogebra.jar")
//@file:DependsOn("/chemin/vers/geogebra5/geogebra_main.jar")
//@file:DependsOn("/chemin/vers/geogebra5/geogebra_gui.jar")
//@file:DependsOn("/chemin/vers/geogebra5/geogebra_algos.jar")

import javax.swing.JFrame
import javax.swing.SwingUtilities

fun main() {
    //GeoGebra::class.java.methods.forEach { println(it) }

    /*SwingUtilities.invokeAndWait {
        val frame = JFrame("GeoGebra via Kotlin JVM")
        val args = CommandLineArguments(arrayOf("--showSplash=false"))

        // Initialisation de l'application GeoGebra Desktop
        val app = GeoGebra.main(args, frame, false)
        val api = app.gbApi // Récupération de l'interface GgbAPI

        // Exécution de commandes mathématiques via l'API
        api.evalCommand("A = (1, 2)")
        api.evalCommand("B = (4, 6)")
        api.evalCommand("c = Cercle(A, B)")
        api.evalCommand("d = Distance(A, B)")

        // Lecture d'un résultat calculé par le moteur
        val distance = api.getValue("d")
        println("Distance AB calculée par GeoGebra : $distance")

        // Optionnel : afficher la fenêtre graphique
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(800, 600)
        frame.isVisible = true
    }*/
}

