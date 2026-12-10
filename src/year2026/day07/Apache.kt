package year2026.day07

//import org.apache.commons.geometry.euclidean.twod.Vector2D
import readInput

/*private sealed interface Instruction {
    data class At(val x: Int, val y: Int): Instruction
    data class From(val from: String, val x: Int, val y: Int): Instruction
    data class Between(val a: String, val b: String): Instruction
    //data class FromMid(val mid: String, val side: String): Instruction
}

// Enveloppe réactive autour du Vector2D d'Apache Commons Geometry
// 1. Contrat de base : tout point possède un nom et des coordonnées calculables
sealed interface PointGeo {
    val nom: String
    val coords: Vector2D
    val x: Double get() = coords.x
    val y: Double get() = coords.y
}

// 2. Point FIXÉ : ses coordonnées sont immuables (aucune méthode deplacer())
class Point(
    val nom: String,
    private var regle: () -> Vector2D,
    var estFixe: Boolean = false
) {
    val coords: Vector2D get() = regle()
    val x: Double get() = coords.x
    val y: Double get() = coords.y

    // Déplacer manuellement (redevient un point libre aux nouvelles coordonnées)
    fun deplacer(nouveauX: Double, nouveauY: Double) {
        check(!estFixe) { "Impossible de déplacer le point fixé $nom" }
        regle = { Vector2D.of(nouveauX, nouveauY) }
    }

    // Attacher ou remplacer la contrainte d'un point déjà existant
    fun contraindre(nouvelleRegle: () -> Vector2D) {
        check(!estFixe) { "Impossible de contraindre le point fixé $nom" }
        regle = nouvelleRegle
    }

    // Contraint le point à des coordonnées (x, y) données et le verrouille
    fun fixer(x: Double, y: Double) {
        //check(!estFixe) { "Le point $nom est déjà fixé" }
        regle = { Vector2D.of(x, y) }
        estFixe = true
    }

    override fun toString() = "$nom(${coords.x}, ${coords.y})"
}

// --- Fonctions de création ---

fun point(nom: String, x: Double, y: Double) =
    Point(nom, { Vector2D.of(x, y) }, estFixe = false)

fun pointFixe(nom: String, x: Double, y: Double) =
    Point(nom, { Vector2D.of(x, y) }, estFixe = true)

// --- Fonctions de règles (utilisables à la création OU avec .contraindre) ---

fun milieuDe(p1: Point, p2: Point): () -> Vector2D =
    { Vector2D.centroid(listOf(p1.coords, p2.coords)) }

fun translationDe(p: Point, delta: Vector2D): () -> Vector2D =
    { p.coords.add(delta) }


fun main() {
    fun parseInput(input: List<String>): Map<String, List<Instruction>> {
        val positions = mutableMapOf<String, List<Instruction>>()

        input.forEach { instruction ->
            val (node, afterNode) = instruction.split(" is ")

            val position = when {
                afterNode.startsWith("at ") ->
                    afterNode.split("at ").last().split(',').let {
                        Instruction.At(it.first().toInt(), it.last().toInt())
                    }

                afterNode.startsWith("between ") ->
                    afterNode.split("between ").last().split(" and ").let {
                        Instruction.Between(it.first(), it.last())
                    }

                else -> afterNode.split(" from ").let { (delta, newNode) ->
                    delta.split(',').let { delta ->
                        Instruction.From(newNode, delta.first().toInt(), delta.last().toInt())
                    }
                }
            }

            val nodePositions = positions.getOrDefault(node, listOf()).toMutableList()
            nodePositions.add(position)
            positions[node] = nodePositions
        }

        return positions
    }

    val testInput = readInput("07", 2026, testData = true)
    val input = readInput("07", 2026)

    val rules = parseInput(testInput)
    println(rules)

    val a = point("A", 0.0 ,0.0)
    val e = point("E", 0.0 ,0.0)
    val d = point("D", 0.0 ,0.0)
    val b = point("B", 0.0 ,0.0)
    val c = point("C", 0.0 ,0.0)
    val g = point("G", 0.0 ,0.0)
    val shovel = point("SHOVEL", 0.0 ,0.0)
    val h = point("H", 0.0 ,0.0)
    val f = point("F", 0.0 ,0.0)


    a.fixer(10606.0 ,13707.0)
    b.contraindre(translationDe( a, Vector2D.of(+17.0,-161.0)))
    c.contraindre(translationDe(d, Vector2D.of(-91.0,+60.0)))
    e.fixer(10379.0,13888.0)
    g.contraindre(translationDe(h, Vector2D.of(0.0,0.0)))
    shovel.contraindre(milieuDe(f ,c))
    f.fixer(9960.0,13817.0)
    d.contraindre(milieuDe(e ,b))

    println(shovel)


    val rules2 = parseInput(input)
    val points = mutableMapOf<String, Point>()

    rules2.keys.forEach { point ->
        points[point] = point(point, 0.0 ,0.0)
    }

    rules2.entries.forEach { (point, rule) ->

    }


    return
    // 1. Placement de 2 points libres
    /*val B = pointLibre("B", 2.0, 4.0)
    val C = pointLibre("C", 6.0, 8.0)

    // 2. Définition du 3e point avec contrainte de milieu : A = milieu de [BC]
    val A = milieu("A", B, C)

    println("--- État initial ---")
    println("$B | $C | $A")
    println("Distance BC : ${B.coords.distance(C.coords)}")

    // 3. Déplacement dynamique de B : A suit automatiquement
    B.deplacer(0.0, 0.0)

    println("\n--- Après déplacement de B en (0, 0) ---")
    println("$B | $C | $A")
    println("Nouvelle distance BC : ${B.coords.distance(C.coords)}")*/


}*/

