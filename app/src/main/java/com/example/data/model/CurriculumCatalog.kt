package com.example.data.model

object CurriculumCatalog {
    val classTiers: List<ClassTier> = listOf(
        ClassTier(
            id = "class_6_8",
            title = "Class 6–8",
            subtitle = "Foundation & Core Concepts",
            subjects = listOf(
                SubjectModule(
                    id = "c68_math",
                    name = "Mathematics",
                    tagline = "Fractions, Linear Equations, Geometry & Mensuration",
                    accentHex = 0xFF00E5FF,
                    chapters = listOf(
                        StudyChapter(
                            id = "c68_m1",
                            title = "Algebraic Expressions & Linear Equations",
                            summary = "Master variables, constants, balancing equations, and solving one-variable word problems systematically.",
                            keyPoints = listOf(
                                "Like terms share identical variable factors and exponents.",
                                "Performing the same operation on both sides preserves equality.",
                                "Transposing a term flips its sign (+ becomes −, × becomes ÷)."
                            ),
                            formulas = listOf(
                                "ax + b = 0  ⇒  x = -b / a",
                                "(a + b)² = a² + 2ab + b²",
                                "(a - b)² = a² - 2ab + b²",
                                "a² - b² = (a - b)(a + b)"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Solve for x: 3x - 7 = 14",
                                    options = listOf("x = 5", "x = 7", "x = 21", "x = 3"),
                                    correctIndex = 1,
                                    explanation = "Add 7 to both sides to get 3x = 21, then divide by 3: x = 7."
                                ),
                                QuizQuestion(
                                    prompt = "Expand (x + 5)²:",
                                    options = listOf("x² + 25", "x² + 5x + 25", "x² + 10x + 25", "2x + 10"),
                                    correctIndex = 2,
                                    explanation = "Using (a + b)² = a² + 2ab + b², we get x² + 10x + 25."
                                )
                            )
                        ),
                        StudyChapter(
                            id = "c68_m2",
                            title = "Perimeter, Area & Volume Basics",
                            summary = "Calculate boundaries, flat surface areas, and 3D capacities for rectangles, triangles, circles, and cuboids.",
                            keyPoints = listOf(
                                "Perimeter measures 1D boundary length (cm, m); Area measures 2D surface (cm², m²).",
                                "Pi (π ≈ 3.14159) is the ratio of circumference to diameter.",
                                "Volume of any uniform prism equals Base Area × Height."
                            ),
                            formulas = listOf(
                                "Area of Triangle = ½ × base × height",
                                "Circumference = 2πr   |   Area of Circle = πr²",
                                "Volume of Cuboid = l × b × h",
                                "Total Surface Area of Cube = 6a²"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "What is the area of a triangle with base 12 cm and height 5 cm?",
                                    options = listOf("60 cm²", "30 cm²", "17 cm²", "34 cm²"),
                                    correctIndex = 1,
                                    explanation = "Area = ½ × 12 × 5 = 30 cm²."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "c68_sci",
                    name = "Science",
                    tagline = "Matter, Force, Light, Cells & Microorganisms",
                    accentHex = 0xFF10B981,
                    chapters = listOf(
                        StudyChapter(
                            id = "c68_s1",
                            title = "Force, Pressure & Friction",
                            summary = "Understand push/pull interactions, contact vs non-contact forces, fluid pressure, and friction reduction.",
                            keyPoints = listOf(
                                "Force has both magnitude and direction (SI unit: Newton, N).",
                                "Pressure = Force / Area; smaller contact area creates higher pressure.",
                                "Rolling friction is always less than sliding friction."
                            ),
                            formulas = listOf(
                                "Pressure (P) = Force (F) / Area (A)  [Pascal, N/m²]",
                                "Liquid Pressure = h × ρ × g"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Which SI unit measures pressure?",
                                    options = listOf("Newton", "Joule", "Pascal", "Watt"),
                                    correctIndex = 2,
                                    explanation = "1 Pascal (Pa) equals 1 Newton per square meter (N/m²)."
                                )
                            )
                        )
                    )
                )
            )
        ),
        ClassTier(
            id = "class_9_10",
            title = "Class 9–10",
            subtitle = "Board Exam Mastery",
            subjects = listOf(
                SubjectModule(
                    id = "c910_math",
                    name = "Mathematics",
                    tagline = "Quadratics, Trigonometry, Coordinate Geometry & Stats",
                    accentHex = 0xFF00E5FF,
                    chapters = listOf(
                        StudyChapter(
                            id = "c910_m1",
                            title = "Quadratic Equations & Discriminant",
                            summary = "Analyze parabola roots using factorization, completing the square, and the quadratic formula.",
                            keyPoints = listOf(
                                "Standard form: ax² + bx + c = 0 where a ≠ 0.",
                                "Discriminant D = b² - 4ac determines the nature of roots.",
                                "D > 0 gives two distinct real roots; D = 0 gives equal roots; D < 0 gives complex roots."
                            ),
                            formulas = listOf(
                                "x = [-b ± √(b² - 4ac)] / (2a)",
                                "Sum of roots (α + β) = -b / a",
                                "Product of roots (αβ) = c / a"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "If D = b² - 4ac = 0 for a quadratic equation, its roots are:",
                                    options = listOf("Imaginary", "Real and unequal", "Real and equal", "Irrational only"),
                                    correctIndex = 2,
                                    explanation = "When D = 0, ±√D vanishes, yielding two identical real roots x = -b/(2a)."
                                ),
                                QuizQuestion(
                                    prompt = "Find the sum of roots of 2x² - 8x + 6 = 0:",
                                    options = listOf("4", "-4", "3", "8"),
                                    correctIndex = 0,
                                    explanation = "Sum = -b/a = -(-8)/2 = 4."
                                )
                            )
                        ),
                        StudyChapter(
                            id = "c910_m2",
                            title = "Trigonometry & Heights/Distances",
                            summary = "Relate right-triangle angles to side ratios and solve elevation/depression problems.",
                            keyPoints = listOf(
                                "sin θ = Opposite / Hypotenuse; cos θ = Adjacent / Hypotenuse.",
                                "tan θ = sin θ / cos θ = Opposite / Adjacent.",
                                "Pythagorean identity holds for all angles: sin²θ + cos²θ = 1."
                            ),
                            formulas = listOf(
                                "sin²θ + cos²θ = 1",
                                "1 + tan²θ = sec²θ",
                                "1 + cot²θ = csc²θ",
                                "sin(90° - θ) = cos θ"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "What is the exact value of sin 30° + cos 60°?",
                                    options = listOf("0.5", "1.0", "√3 / 2", "1.5"),
                                    correctIndex = 1,
                                    explanation = "sin 30° = 0.5 and cos 60° = 0.5, so their sum is 1.0."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "c910_phy",
                    name = "Physics",
                    tagline = "Laws of Motion, Electricity, Optics & Magnetism",
                    accentHex = 0xFF8B5CF6,
                    chapters = listOf(
                        StudyChapter(
                            id = "c910_p1",
                            title = "Electricity, Ohm's Law & Power",
                            summary = "Analyze series vs parallel circuits, resistance networks, Joule heating, and electrical power.",
                            keyPoints = listOf(
                                "At constant temperature, current I is directly proportional to voltage V.",
                                "Series resistors add directly: R_eq = R₁ + R₂; parallel reciprocals add.",
                                "1 kWh (1 commercial unit) = 3.6 × 10⁶ Joules."
                            ),
                            formulas = listOf(
                                "V = I × R   |   R = ρL / A",
                                "P = V × I = I²R = V² / R",
                                "Heat (H) = I²Rt"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Two 6 Ω resistors connected in parallel have an equivalent resistance of:",
                                    options = listOf("12 Ω", "6 Ω", "3 Ω", "1.5 Ω"),
                                    correctIndex = 2,
                                    explanation = "1/R_eq = 1/6 + 1/6 = 2/6 = 1/3, so R_eq = 3 Ω."
                                )
                            )
                        ),
                        StudyChapter(
                            id = "c910_p2",
                            title = "Light: Reflection & Refraction",
                            summary = "Solve mirror/lens ray diagrams, Snell's law, refractive index, and optical power problems.",
                            keyPoints = listOf(
                                "Angle of incidence equals angle of reflection (∠i = ∠r).",
                                "Concave mirrors converge light; convex mirrors always form virtual, diminished images.",
                                "Power of a lens in Diopters is reciprocal of focal length in meters."
                            ),
                            formulas = listOf(
                                "Mirror Formula: 1/f = 1/v + 1/u",
                                "Lens Formula: 1/f = 1/v - 1/u",
                                "Snell's Law: n₁ sin i = n₂ sin r",
                                "Power P = 1 / f(meters)"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "A convex lens has focal length +50 cm. What is its power?",
                                    options = listOf("+0.5 D", "+2.0 D", "-2.0 D", "+50 D"),
                                    correctIndex = 1,
                                    explanation = "f = 0.5 m, so P = 1 / 0.5 = +2.0 Diopters."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "c910_chem",
                    name = "Chemistry",
                    tagline = "Chemical Reactions, Acids/Bases, Carbon & Metals",
                    accentHex = 0xFFF59E0B,
                    chapters = listOf(
                        StudyChapter(
                            id = "c910_c1",
                            title = "Acids, Bases, Salts & pH Scale",
                            summary = "Explore H⁺/OH⁻ ion behavior, neutralization reactions, indicators, and common industrial salts.",
                            keyPoints = listOf(
                                "pH < 7 is acidic, pH = 7 is neutral, pH > 7 is basic (alkaline).",
                                "Acid + Base → Salt + Water (Neutralization).",
                                "Baking soda is NaHCO₃; Washing soda is Na₂CO₃·10H₂O."
                            ),
                            formulas = listOf(
                                "pH = -log₁₀[H⁺]",
                                "HCl + NaOH → NaCl + H₂O",
                                "Ca(OH)₂ + Cl₂ → CaOCl₂ + H₂O"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Which solution has the highest concentration of H⁺ ions?",
                                    options = listOf("pH = 2", "pH = 5", "pH = 7", "pH = 11"),
                                    correctIndex = 0,
                                    explanation = "Lower pH corresponds exponentially to higher H⁺ ion concentration."
                                )
                            )
                        )
                    )
                )
            )
        ),
        ClassTier(
            id = "class_11_12",
            title = "Class 11–12",
            subtitle = "Senior Science & Engineering Prep",
            subjects = listOf(
                SubjectModule(
                    id = "c1112_math",
                    name = "Calculus & Vectors",
                    tagline = "Limits, Derivatives, Integrals, Matrices & 3D Vectors",
                    accentHex = 0xFF00E5FF,
                    chapters = listOf(
                        StudyChapter(
                            id = "c1112_m1",
                            title = "Differential & Integral Calculus",
                            summary = "Master rate of change, chain rule, maxima/minima optimization, and definite integration.",
                            keyPoints = listOf(
                                "Derivative gives instantaneous slope; integral computes accumulated area.",
                                "At local extrema, f'(x) = 0 and f''(x) determines concavity.",
                                "Fundamental Theorem connects antiderivatives to definite integrals."
                            ),
                            formulas = listOf(
                                "d/dx (xⁿ) = n·xⁿ⁻¹",
                                "d/dx (sin x) = cos x   |   d/dx (eˣ) = eˣ",
                                "∫ xⁿ dx = xⁿ⁺¹ / (n + 1) + C  (n ≠ -1)",
                                "∫ u dv = uv - ∫ v du"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "What is d/dx (3x⁴ + 5x)?",
                                    options = listOf("12x³ + 5", "12x⁴ + 5", "3x³ + 5", "12x³"),
                                    correctIndex = 0,
                                    explanation = "Apply power rule term-by-term: 3(4x³) + 5(1) = 12x³ + 5."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "c1112_phy",
                    name = "Mechanics & EM",
                    tagline = "Kinematics, Rotational Dynamics, Electrostatics & Waves",
                    accentHex = 0xFF10B981,
                    chapters = listOf(
                        StudyChapter(
                            id = "c1112_p1",
                            title = "Kinematics & Work-Energy Theorem",
                            summary = "Solve projectile trajectories, conservation of momentum, and kinetic-potential transformations.",
                            keyPoints = listOf(
                                "Horizontal projectile velocity remains constant when air drag is ignored.",
                                "Net work done by all forces equals change in kinetic energy (ΔK).",
                                "Total mechanical energy is conserved under conservative forces."
                            ),
                            formulas = listOf(
                                "v = u + at   |   s = ut + ½at²   |   v² = u² + 2as",
                                "Range R = (u² sin 2θ) / g",
                                "KE = ½mv²   |   PE = mgh"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "At what launch angle does a projectile achieve maximum horizontal range?",
                                    options = listOf("30°", "45°", "60°", "90°"),
                                    correctIndex = 1,
                                    explanation = "sin(2θ) peaks at 1 when 2θ = 90°, so θ = 45°."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "c1112_cs",
                    name = "Computer Science",
                    tagline = "Data Structures, Algorithms, SQL & Boolean Logic",
                    accentHex = 0xFF8B5CF6,
                    chapters = listOf(
                        StudyChapter(
                            id = "c1112_cs1",
                            title = "Time Complexity & Core Data Structures",
                            summary = "Analyze Big-O complexity across arrays, stacks, queues, hash maps, trees, and sorting algorithms.",
                            keyPoints = listOf(
                                "Binary Search requires sorted data and runs in O(log n) time.",
                                "Stack follows LIFO; Queue follows FIFO.",
                                "Merge Sort guarantees O(n log n) worst-case time complexity."
                            ),
                            formulas = listOf(
                                "Binary Search: O(log₂ n)",
                                "Hash Table Avg Lookup: O(1)",
                                "Merge Sort / Heap Sort: O(n log n)"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Which data structure operates in Last-In, First-Out (LIFO) order?",
                                    options = listOf("Queue", "Stack", "Linked List", "Min-Heap"),
                                    correctIndex = 1,
                                    explanation = "A Stack pushes and pops elements from the top in LIFO order."
                                )
                            )
                        )
                    )
                )
            )
        ),
        ClassTier(
            id = "competitive",
            title = "Competitive",
            subtitle = "JEE, NEET, Coding & Aptitude",
            subjects = listOf(
                SubjectModule(
                    id = "comp_apt",
                    name = "Quantitative Aptitude",
                    tagline = "Permutations, Probability, Ratios & Speed-Math Tricks",
                    accentHex = 0xFFF59E0B,
                    chapters = listOf(
                        StudyChapter(
                            id = "comp_a1",
                            title = "Permutations, Combinations & Probability",
                            summary = "Count arrangements vs selections rapidly and compute conditional probabilities.",
                            keyPoints = listOf(
                                "Use nPr when order matters; use nCr when selecting subsets.",
                                "P(A) + P(not A) = 1 always holds.",
                                "Bayes' Theorem updates probability given new evidence."
                            ),
                            formulas = listOf(
                                "nPr = n! / (n - r)!",
                                "nCr = n! / [r!(n - r)!]",
                                "P(A ∪ B) = P(A) + P(B) - P(A ∩ B)"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "In how many ways can 3 students be chosen from 5?",
                                    options = listOf("10", "15", "60", "20"),
                                    correctIndex = 0,
                                    explanation = "5C3 = (5 × 4) / (2 × 1) = 10."
                                )
                            )
                        )
                    )
                ),
                SubjectModule(
                    id = "comp_bio",
                    name = "Biology & Genetics",
                    tagline = "DNA Replication, Mendel's Laws, Enzymes & Human Physiology",
                    accentHex = 0xFF10B981,
                    chapters = listOf(
                        StudyChapter(
                            id = "comp_b1",
                            title = "Molecular Genetics & Central Dogma",
                            summary = "Trace genetic information flow from DNA replication to mRNA transcription and ribosomal translation.",
                            keyPoints = listOf(
                                "DNA bases pair A–T (2 H-bonds) and G–C (3 H-bonds).",
                                "RNA uses Uracil (U) instead of Thymine (T).",
                                "Mitochondria generate ATP via oxidative phosphorylation."
                            ),
                            formulas = listOf(
                                "DNA → (Transcription) → mRNA → (Translation) → Protein",
                                "Chargaff's Rule: [A] = [T], [G] = [C]"
                            ),
                            quiz = listOf(
                                QuizQuestion(
                                    prompt = "Which nitrogenous base is found in RNA but NOT in DNA?",
                                    options = listOf("Adenine", "Guanine", "Uracil", "Cytosine"),
                                    correctIndex = 2,
                                    explanation = "RNA replaces Thymine with Uracil."
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}
