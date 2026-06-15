package com.example.math

import kotlin.math.*

data class Vector3D(val x: Float, val y: Float, val z: Float) {
    fun rotateX(angleRad: Float): Vector3D {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        return Vector3D(x, y * cosA - z * sinA, y * sinA + z * cosA)
    }

    fun rotateY(angleRad: Float): Vector3D {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        return Vector3D(x * cosA + z * sinA, y, -x * sinA + z * cosA)
    }

    fun rotateZ(angleRad: Float): Vector3D {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        return Vector3D(x * cosA - y * sinA, x * sinA + y * cosA, z)
    }
}

data class Edge3D(val u: Int, val v: Int)
data class Face3D(val indices: List<Int>, val avgZ: Float = 0f, val colorAlpha: Float = 0.2f)

sealed class GeometryShape(
    val name: String,
    val description: String,
    val iconName: String,
    val formulaVolume: String,
    val formulaSurface: String
) {
    abstract fun calculateVolume(): Double
    abstract fun calculateSurfaceArea(): Double
    abstract fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>>
    abstract fun getInputs(): List<ShapeInput>
    abstract fun withInputs(values: Map<String, Double>): GeometryShape

    data class ShapeInput(
        val key: String,
        val label: String,
        val defaultValue: Double,
        val min: Double = 0.1,
        val max: Double = 100.0
    )

    // --- 1. Cube ---
    class Cube(val side: Double = 4.0) : GeometryShape(
        name = "Cube",
        description = "A symmetrical three-dimensional shape, either solid or hollow, contained by six equal squares.",
        iconName = "cube",
        formulaVolume = "V = s³",
        formulaSurface = "A = 6s²"
    ) {
        override fun calculateVolume(): Double = side * side * side
        override fun calculateSurfaceArea(): Double = 6.0 * side * side

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("side", "Side length (s)", 4.0, max = 20.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return Cube(values["side"] ?: side)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val s = (side / 2.0).toFloat()
            val vertices = listOf(
                Vector3D(-s, -s, -s), // 0
                Vector3D(s, -s, -s),  // 1
                Vector3D(s, s, -s),   // 2
                Vector3D(-s, s, -s),  // 3
                Vector3D(-s, -s, s),  // 4
                Vector3D(s, -s, s),   // 5
                Vector3D(s, s, s),    // 6
                Vector3D(-s, s, s)    // 7
            )
            val edges = listOf(
                Edge3D(0, 1), Edge3D(1, 2), Edge3D(2, 3), Edge3D(3, 0), // Front gate
                Edge3D(4, 5), Edge3D(5, 6), Edge3D(6, 7), Edge3D(7, 4), // Back gate
                Edge3D(0, 4), Edge3D(1, 5), Edge3D(2, 6), Edge3D(3, 7)  // Connectors
            )
            return Pair(vertices, edges)
        }
    }

    // --- 2. Cylinder ---
    class Cylinder(val radius: Double = 2.0, val height: Double = 5.0) : GeometryShape(
        name = "Cylinder",
        description = "A solid geometric figure with straight parallel sides and a circular cross-section.",
        iconName = "cylinder",
        formulaVolume = "V = πr²h",
        formulaSurface = "A = 2πr(r + h)"
    ) {
        override fun calculateVolume(): Double = PI * radius * radius * height
        override fun calculateSurfaceArea(): Double = 2.0 * PI * radius * (radius + height)

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("radius", "Radius (r)", 2.0, max = 15.0),
            ShapeInput("height", "Height (h)", 5.0, max = 25.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return Cylinder(values["radius"] ?: radius, values["height"] ?: height)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val segments = 24
            val vertices = mutableListOf<Vector3D>()
            val edges = mutableListOf<Edge3D>()

            val r = radius.toFloat()
            val h = (height / 2.0).toFloat()

            // Bottom Circle (y = -h)
            for (i in 0 until segments) {
                val angle = (2 * PI * i / segments).toFloat()
                vertices.add(Vector3D(r * cos(angle), -h, r * sin(angle)))
            }
            // Top Circle (y = h)
            for (i in 0 until segments) {
                val angle = (2 * PI * i / segments).toFloat()
                vertices.add(Vector3D(r * cos(angle), h, r * sin(angle)))
            }

            // Edges for circles
            for (i in 0 until segments) {
                val next = (i + 1) % segments
                edges.add(Edge3D(i, next))                     // bottom base
                edges.add(Edge3D(i + segments, next + segments)) // top base
                // Side lines supporting cylinder cage
                if (i % 4 == 0) {
                    edges.add(Edge3D(i, i + segments))
                }
            }

            return Pair(vertices, edges)
        }
    }

    // --- 3. Sphere ---
    class Sphere(val radius: Double = 3.0) : GeometryShape(
        name = "Sphere",
        description = "A perfectly round geometrical object in three-dimensional space that is the surface of a completely round ball.",
        iconName = "sphere",
        formulaVolume = "V = 4/3 πr³",
        formulaSurface = "A = 4πr²"
    ) {
        override fun calculateVolume(): Double = (4.0 / 3.0) * PI * radius * radius * radius
        override fun calculateSurfaceArea(): Double = 4.0 * PI * radius * radius

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("radius", "Radius (r)", 3.0, max = 15.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return Sphere(values["radius"] ?: radius)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val stacks = 12
            val slices = 16
            val vertices = mutableListOf<Vector3D>()
            val edges = mutableListOf<Edge3D>()
            val r = radius.toFloat()

            for (latitude in 0..stacks) {
                val phi = (PI * latitude / stacks).toFloat()
                val sinPhi = sin(phi)
                val cosPhi = cos(phi)

                for (longitude in 0 until slices) {
                    val theta = (2 * PI * longitude / slices).toFloat()
                    val x = r * sinPhi * cos(theta)
                    val y = r * cosPhi
                    val z = r * sinPhi * sin(theta)
                    vertices.add(Vector3D(x, y, z))
                }
            }

            // Edges connecting grid
            for (latitude in 0 until stacks) {
                for (longitude in 0 until slices) {
                    val current = latitude * slices + longitude
                    val nextLong = latitude * slices + (longitude + 1) % slices
                    val nextLat = (latitude + 1) * slices + longitude

                    edges.add(Edge3D(current, nextLong)) // Latitude lines
                    edges.add(Edge3D(current, nextLat))  // Longitude lines
                }
            }

            return Pair(vertices, edges)
        }
    }

    // --- 4. Cone ---
    class Cone(val radius: Double = 2.5, val height: Double = 5.0) : GeometryShape(
        name = "Cone",
        description = "A shape tapering smoothly from a flat circular base to a point called the apex.",
        iconName = "cone",
        formulaVolume = "V = 1/3 πr²h",
        formulaSurface = "A = πr(r + s) where s = √(r² + h²)"
    ) {
        override fun calculateVolume(): Double = (1.0 / 3.0) * PI * radius * radius * height
        override fun calculateSurfaceArea(): Double {
            val s = sqrt(radius * radius + height * height)
            return PI * radius * (radius + s)
        }

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("radius", "Radius (r)", 2.5, max = 15.0),
            ShapeInput("height", "Height (h)", 5.0, max = 25.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return Cone(values["radius"] ?: radius, values["height"] ?: height)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val segments = 24
            val vertices = mutableListOf<Vector3D>()
            val edges = mutableListOf<Edge3D>()
            val r = radius.toFloat()
            val h = (height / 2.0).toFloat()

            // Base circle at y = -h
            for (i in 0 until segments) {
                val angle = (2 * PI * i / segments).toFloat()
                vertices.add(Vector3D(r * cos(angle), -h, r * sin(angle)))
            }

            // Apex at y = h
            val apexIndex = segments
            vertices.add(Vector3D(0f, h, 0f))

            // Connect Base Circle and Apex
            for (i in 0 until segments) {
                val next = (i + 1) % segments
                edges.add(Edge3D(i, next)) // circular base
                if (i % 4 == 0) {
                    edges.add(Edge3D(i, apexIndex)) // Apex segments
                }
            }

            return Pair(vertices, edges)
        }
    }

    // --- 5. Rectangular Prism ---
    class RectangularPrism(val length: Double = 5.0, val width: Double = 3.0, val height: Double = 4.0) : GeometryShape(
        name = "Rect Prism",
        description = "A solid-state 3D object which has six faces that are all rectangles.",
        iconName = "cuboid",
        formulaVolume = "V = l × w × h",
        formulaSurface = "A = 2(lw + lh + wh)"
    ) {
        override fun calculateVolume(): Double = length * width * height
        override fun calculateSurfaceArea(): Double = 2.0 * (length * width + length * height + width * height)

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("length", "Length (l)", 5.0, max = 25.0),
            ShapeInput("width", "Width (w)", 3.0, max = 25.0),
            ShapeInput("height", "Height (h)", 4.0, max = 25.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return RectangularPrism(values["length"] ?: length, values["width"] ?: width, values["height"] ?: height)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val l = (length / 2.0).toFloat()
            val w = (width / 2.0).toFloat()
            val h = (height / 2.0).toFloat()

            val vertices = listOf(
                Vector3D(-l, -h, -w), // 0
                Vector3D(l, -h, -w),  // 1
                Vector3D(l, h, -w),   // 2
                Vector3D(-l, h, -w),  // 3
                Vector3D(-l, -h, w),  // 4
                Vector3D(l, -h, w),   // 5
                Vector3D(l, h, w),    // 6
                Vector3D(-l, h, w)    // 7
            )
            val edges = listOf(
                Edge3D(0, 1), Edge3D(1, 2), Edge3D(2, 3), Edge3D(3, 0), // Base
                Edge3D(4, 5), Edge3D(5, 6), Edge3D(6, 7), Edge3D(7, 4), // Top
                Edge3D(0, 4), Edge3D(1, 5), Edge3D(2, 6), Edge3D(3, 7)  // Columns
            )
            return Pair(vertices, edges)
        }
    }

    // --- 6. Square Pyramid ---
    class SquarePyramid(val baseEdge: Double = 4.0, val height: Double = 5.0) : GeometryShape(
        name = "Square Pyr",
        description = "A pyramid having a square base and four triangular faces radiating upwards into an apex.",
        iconName = "pyramid",
        formulaVolume = "V = 1/3 a²h",
        formulaSurface = "A = a² + 2a√( (a/2)² + h² )"
    ) {
        override fun calculateVolume(): Double = (1.0 / 3.0) * baseEdge * baseEdge * height
        override fun calculateSurfaceArea(): Double {
            val slantHeight = sqrt((baseEdge / 2.0) * (baseEdge / 2.0) + height * height)
            return baseEdge * baseEdge + 2.0 * baseEdge * slantHeight
        }

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("baseEdge", "Base Edge (a)", 4.0, max = 20.0),
            ShapeInput("height", "Height (h)", 5.0, max = 25.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return SquarePyramid(values["baseEdge"] ?: baseEdge, values["height"] ?: height)
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val a = (baseEdge / 2.0).toFloat()
            val h = (height / 2.0).toFloat()

            // 4 Base Vertices at y = -h, Apex at y = h
            val vertices = listOf(
                Vector3D(-a, -h, -a), // 0
                Vector3D(a, -h, -a),  // 1
                Vector3D(a, -h, a),   // 2
                Vector3D(-a, -h, a),  // 3
                Vector3D(0f, h, 0f)   // 4 (Apex)
            )

            val edges = listOf(
                Edge3D(0, 1), Edge3D(1, 2), Edge3D(2, 3), Edge3D(3, 0), // Base loop
                Edge3D(0, 4), Edge3D(1, 4), Edge3D(2, 4), Edge3D(3, 4)  // Apex spokes
            )
            return Pair(vertices, edges)
        }
    }

    // --- 7. Torus ---
    class Torus(val majorRadius: Double = 4.0, val minorRadius: Double = 1.2) : GeometryShape(
        name = "Torus",
        description = "A donut-shaped surface of revolution generated by revolving a circle in three-dimensional space.",
        iconName = "torus",
        formulaVolume = "V = 2π²Rr²",
        formulaSurface = "A = 4π²Rr"
    ) {
        override fun calculateVolume(): Double = 2.0 * PI * PI * majorRadius * minorRadius * minorRadius
        override fun calculateSurfaceArea(): Double = 4.0 * PI * PI * majorRadius * minorRadius

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("majorRadius", "Major Rad (R)", 4.0, min = 1.5, max = 15.0),
            ShapeInput("minorRadius", "Minor Rad (r)", 1.2, min = 0.2, max = 5.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            val R = values["majorRadius"] ?: majorRadius
            val r = values["minorRadius"] ?: minorRadius
            return Torus(R, if (r >= R) R * 0.4 else r) // Ensure minor is always less than major to avoid self-intersection
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val ringSegments = 16
            val tubeSegments = 12
            val vertices = mutableListOf<Vector3D>()
            val edges = mutableListOf<Edge3D>()

            val R = majorRadius.toFloat()
            val r = minorRadius.toFloat()

            for (i in 0 until ringSegments) {
                val u = (2 * PI * i / ringSegments).toFloat()
                val cosU = cos(u)
                val sinU = sin(u)

                for (j in 0 until tubeSegments) {
                    val v = (2 * PI * j / tubeSegments).toFloat()
                    val cosV = cos(v)
                    val sinV = sin(v)

                    val x = (R + r * cosV) * cosU
                    val y = r * sinV
                    val z = (R + r * cosV) * sinU

                    vertices.add(Vector3D(x, y, z))
                }
            }

            // Create grid edges
            for (i in 0 until ringSegments) {
                for (j in 0 until tubeSegments) {
                    val curr = i * tubeSegments + j
                    val nextTube = i * tubeSegments + (j + 1) % tubeSegments
                    val nextRing = ((i + 1) % ringSegments) * tubeSegments + j

                    edges.add(Edge3D(curr, nextTube))
                    edges.add(Edge3D(curr, nextRing))
                }
            }

            return Pair(vertices, edges)
        }
    }

    // --- 8. Triangular Prism ---
    class TriangularPrism(val baseSide: Double = 4.0, val baseHeight: Double = 3.5, val prismLength: Double = 6.0) : GeometryShape(
        name = "Tri Prism",
        description = "A prism composed of two triangular bases and three rectangular sides.",
        iconName = "prism",
        formulaVolume = "V = 1/2 a × h × l",
        formulaSurface = "A = ah + 3al (for Equilateral Base)"
    ) {
        override fun calculateVolume(): Double = 0.5 * baseSide * baseHeight * prismLength
        override fun calculateSurfaceArea(): Double = baseSide * baseHeight + 3.0 * baseSide * prismLength

        override fun getInputs(): List<ShapeInput> = listOf(
            ShapeInput("baseSide", "Base Side (a)", 4.0, max = 20.0),
            ShapeInput("baseHeight", "Base Height (h)", 3.5, max = 20.0),
            ShapeInput("prismLength", "Prism Length (l)", 6.0, max = 25.0)
        )

        override fun withInputs(values: Map<String, Double>): GeometryShape {
            return TriangularPrism(
                values["baseSide"] ?: baseSide,
                values["baseHeight"] ?: baseHeight,
                values["prismLength"] ?: prismLength
            )
        }

        override fun generateMesh(): Pair<List<Vector3D>, List<Edge3D>> {
            val a = (baseSide / 2.0).toFloat()
            val h = baseHeight.toFloat()
            val l = (prismLength / 2.0).toFloat()

            // Front base triangle at z = -l, Apex of triangle at top center
            // Base at y = -h/3, Apex at y = 2h/3
            val yBase = -h / 3f
            val yApex = 2 * h / 3f

            val vertices = listOf(
                Vector3D(-a, yBase, -l),  // 0 Front bottom-left
                Vector3D(a, yBase, -l),   // 1 Front bottom-right
                Vector3D(0f, yApex, -l),  // 2 Front top apex
                Vector3D(-a, yBase, l),   // 3 Back bottom-left
                Vector3D(a, yBase, l),    // 4 Back bottom-right
                Vector3D(0f, yApex, l)    // 5 Back top apex
            )

            val edges = listOf(
                Edge3D(0, 1), Edge3D(1, 2), Edge3D(2, 0), // Front Triangle
                Edge3D(3, 4), Edge3D(4, 5), Edge3D(5, 3), // Back Triangle
                Edge3D(0, 3), Edge3D(1, 4), Edge3D(2, 5)  // Side Connectors
            )
            return Pair(vertices, edges)
        }
    }
}
