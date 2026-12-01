package com.example.data.model

object ReferenceCatalog {
    val periodicElements: List<ChemicalElement> = listOf(
        ChemicalElement(1, "H", "Hydrogen", "1.008", "Nonmetal", "1s¹", "Lightest element and primary fuel of stars."),
        ChemicalElement(2, "He", "Helium", "4.0026", "Noble Gas", "1s²", "Inert monatomic gas used in cryogenics and balloons."),
        ChemicalElement(3, "Li", "Lithium", "6.94", "Alkali Metal", "[He] 2s¹", "Lightest metal; core of rechargeable Li-ion batteries."),
        ChemicalElement(4, "Be", "Beryllium", "9.0122", "Alkaline Earth", "[He] 2s²", "Stiff, lightweight metal used in aerospace alloys."),
        ChemicalElement(5, "B", "Boron", "10.81", "Metalloid", "[He] 2s² 2p¹", "Key semiconductor dopant and borosilicate glass component."),
        ChemicalElement(6, "C", "Carbon", "12.011", "Nonmetal", "[He] 2s² 2p²", "Backbone of all organic chemistry; forms diamond & graphene."),
        ChemicalElement(7, "N", "Nitrogen", "14.007", "Nonmetal", "[He] 2s² 2p³", "Makes up 78% of Earth's atmosphere; vital for amino acids."),
        ChemicalElement(8, "O", "Oxygen", "15.999", "Nonmetal", "[He] 2s² 2p⁴", "Essential for cellular respiration and combustion."),
        ChemicalElement(9, "F", "Fluorine", "18.998", "Halogen", "[He] 2s² 2p⁵", "Most electronegative element on the periodic table."),
        ChemicalElement(10, "Ne", "Neon", "20.180", "Noble Gas", "[He] 2s² 2p⁶", "Glows bright reddish-orange in high-voltage discharge tubes."),
        ChemicalElement(11, "Na", "Sodium", "22.990", "Alkali Metal", "[Ne] 3s¹", "Highly reactive soft metal; essential electrolyte ion."),
        ChemicalElement(12, "Mg", "Magnesium", "24.305", "Alkaline Earth", "[Ne] 3s²", "Central atom of chlorophyll; burns with brilliant white light."),
        ChemicalElement(13, "Al", "Aluminium", "26.982", "Post-Transition", "[Ne] 3s² 3p¹", "Abundant lightweight corrosion-resistant metal."),
        ChemicalElement(14, "Si", "Silicon", "28.085", "Metalloid", "[Ne] 3s² 3p²", "Foundation of modern microchips, CPUs, and solar cells."),
        ChemicalElement(15, "P", "Phosphorus", "30.974", "Nonmetal", "[Ne] 3s² 3p³", "Critical component of DNA, RNA, and ATP energy molecules."),
        ChemicalElement(16, "S", "Sulfur", "32.06", "Nonmetal", "[Ne] 3s² 3p⁴", "Yellow nonmetal used in sulfuric acid and vulcanizing rubber."),
        ChemicalElement(17, "Cl", "Chlorine", "35.45", "Halogen", "[Ne] 3s² 3p⁵", "Strong oxidizing halogen used in water purification and PVC."),
        ChemicalElement(18, "Ar", "Argon", "39.948", "Noble Gas", "[Ne] 3s² 3p⁶", "Third most abundant gas in Earth's atmosphere (~0.93%)."),
        ChemicalElement(19, "K", "Potassium", "39.098", "Alkali Metal", "[Ar] 4s¹", "Vital nerve-signaling ion; reacts vigorously with water."),
        ChemicalElement(20, "Ca", "Calcium", "40.078", "Alkaline Earth", "[Ar] 4s²", "Structural mineral in bones, teeth, and limestone."),
        ChemicalElement(22, "Ti", "Titanium", "47.867", "Transition Metal", "[Ar] 3d² 4s²", "Ultra-strong, biocompatible metal used in spacecraft & implants."),
        ChemicalElement(24, "Cr", "Chromium", "51.996", "Transition Metal", "[Ar] 3d⁵ 4s¹", "Provides mirror luster and corrosion resistance in stainless steel."),
        ChemicalElement(26, "Fe", "Iron", "55.845", "Transition Metal", "[Ar] 3d⁶ 4s²", "Core of steel alloys and oxygen-carrying hemoglobin."),
        ChemicalElement(29, "Cu", "Copper", "63.546", "Transition Metal", "[Ar] 3d¹⁰ 4s¹", "High-conductivity reddish metal used in electrical wiring."),
        ChemicalElement(30, "Zn", "Zinc", "65.38", "Transition Metal", "[Ar] 3d¹⁰ 4s²", "Used for galvanizing steel against rust and in dry-cell batteries."),
        ChemicalElement(47, "Ag", "Silver", "107.87", "Transition Metal", "[Kr] 4d¹⁰ 5s¹", "Highest electrical and thermal conductivity of any element."),
        ChemicalElement(53, "I", "Iodine", "126.90", "Halogen", "[Kr] 4d¹⁰ 5s² 5p⁵", "Essential trace element for thyroid hormones; turns starch blue-black."),
        ChemicalElement(74, "W", "Tungsten", "183.84", "Transition Metal", "[Xe] 4f¹⁴ 5d⁴ 6s²", "Highest melting point of all pure metals (3422 °C)."),
        ChemicalElement(79, "Au", "Gold", "196.97", "Transition Metal", "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", "Chemically inert, malleable precious metal used in microelectronics."),
        ChemicalElement(80, "Hg", "Mercury", "200.59", "Transition Metal", "[Xe] 4f¹⁴ 5d¹⁰ 6s²", "Only metal that is liquid at standard room temperature."),
        ChemicalElement(82, "Pb", "Lead", "207.2", "Post-Transition", "[Xe] 4f¹⁴ 5d¹⁰ 6s² 6p²", "Dense metal used in radiation shielding and lead-acid batteries."),
        ChemicalElement(92, "U", "Uranium", "238.03", "Actinide", "[Rn] 5f³ 6d¹ 7s²", "Heavy radioactive element powering nuclear fission reactors.")
    )

    val formulaVault: List<FormulaItem> = listOf(
        FormulaItem("Algebra", "Quadratic Roots", "x = [-b ± √(b² - 4ac)] / 2a", "Solves ax² + bx + c = 0"),
        FormulaItem("Algebra", "Sum of Arithmetic Series", "Sₙ = n/2 · [2a + (n - 1)d]", "a = first term, d = common difference"),
        FormulaItem("Algebra", "Sum of Geometric Series", "Sₙ = a(rⁿ - 1) / (r - 1)", "Valid for r ≠ 1"),
        FormulaItem("Algebra", "Logarithm Base Change", "log_b(x) = ln(x) / ln(b)", "Convert between log bases"),
        FormulaItem("Trigonometry", "Pythagorean Identity", "sin²θ + cos²θ = 1", "Holds for all real angles θ"),
        FormulaItem("Trigonometry", "Double Angle (Sine)", "sin(2θ) = 2 sinθ cosθ", "Key identity in projectile range & calculus"),
        FormulaItem("Trigonometry", "Law of Cosines", "c² = a² + b² - 2ab cos C", "Generalizes Pythagoras to any triangle"),
        FormulaItem("Calculus", "Product Rule", "(uv)' = u'v + uv'", "Derivative of product of two functions"),
        FormulaItem("Calculus", "Quotient Rule", "(u/v)' = (u'v - uv') / v²", "Where v(x) ≠ 0"),
        FormulaItem("Calculus", "Standard Gaussian Integral", "∫ e⁻ˣ² dx (-∞..∞) = √π", "Fundamental in probability & statistics"),
        FormulaItem("Physics", "Newton's Gravitation", "F = G · m₁m₂ / r²", "G = 6.674 × 10⁻¹¹ N·m²/kg²"),
        FormulaItem("Physics", "Kinetic & Potential Energy", "K = ½mv²   |   U = mgh", "Total mechanical E = K + U"),
        FormulaItem("Physics", "Ideal Gas Law", "PV = nRT", "R = 8.314 J/(mol·K)"),
        FormulaItem("Physics", "Einstein Mass-Energy", "E = mc²", "c = 2.998 × 10⁸ m/s"),
        FormulaItem("Chemistry", "Molarity", "M = moles of solute / Volume (L)", "Unit: mol/L"),
        FormulaItem("Chemistry", "Gibbs Free Energy", "ΔG = ΔH - TΔS", "ΔG < 0 indicates spontaneous reaction")
    )

    val starterFlashcards: List<Triple<String, String, String>> = listOf(
        Triple("Physics", "What is the SI unit of Electric Charge?", "Coulomb (C), where 1 C = 1 Ampere × 1 second."),
        Triple("Chemistry", "What is Avogadro's Constant (Nₐ)?", "6.022 × 10²³ particles per mole."),
        Triple("Mathematics", "What is the derivative of ln(x)?", "1 / x  (for x > 0)."),
        Triple("Computer Science", "What is the worst-case time complexity of QuickSort vs MergeSort?", "QuickSort: O(n²) | MergeSort: O(n log n)."),
        Triple("Biology", "Which organelle is the powerhouse generating ATP?", "Mitochondria (via cellular respiration).")
    )
}
