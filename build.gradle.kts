import org.gradle.api.artifacts.ProjectDependency

plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

val graphCheck = tasks.register("checkModuleGraph") {
    group = "verification"
    description = "Checks the allowed Folda project dependency graph and cycles."
}

gradle.projectsEvaluated {
    val observedEdges = allprojects.flatMap { project ->
        project.configurations.flatMap { configuration ->
            val name = configuration.name
            val isTest = name.startsWith("test", ignoreCase = true) || name.startsWith("androidTest", ignoreCase = true) || name.contains("UnitTest", ignoreCase = true) || name.contains("AndroidTest", ignoreCase = true)
            val tracksDependencies = name == "api" || name == "implementation" ||
                name == "compileOnly" || name == "runtimeOnly" ||
                name.endsWith("Api") || name.endsWith("Implementation") ||
                name.endsWith("CompileOnly") || name.endsWith("RuntimeOnly")
            if (!tracksDependencies) emptyList() else
                configuration.allDependencies.withType(ProjectDependency::class.java).map { dependency ->
                    "${project.path}|$name|${dependency.path}|$isTest"
                }
        }
    }.sorted()

    graphCheck.configure {
        inputs.property("observedProjectEdges", observedEdges)
        doLast {
            val allowedProduction = mapOf(
                ":app" to setOf(":data:files", ":core:designsystem", ":feature:home"),
                ":feature:home" to setOf(":data:files"),
                ":data:files" to emptySet(),
                ":core:designsystem" to emptySet(),
            )
            val allowedTest = emptyMap<String, Set<String>>()
            val productionEdges = mutableMapOf<String, MutableSet<String>>()
            val testEdges = mutableMapOf<String, MutableSet<String>>()
            val violations = mutableListOf<String>()

            observedEdges.forEach { encoded ->
                val (source, configuration, target, isTestValue) = encoded.split('|')
                val isTest = isTestValue.toBoolean()
                val expected = if (isTest) allowedTest[source].orEmpty() else allowedProduction[source].orEmpty()
                val edges = if (isTest) testEdges else productionEdges
                edges.getOrPut(source) { linkedSetOf() }.add(target)
                if (target !in expected) violations += "$source --$configuration--> $target is not allowed"
            }

            allowedProduction.forEach { (source, expected) ->
                val actual = productionEdges[source].orEmpty()
                (expected - actual).forEach { target -> violations += "$source is missing required edge to $target" }
            }

            fun findCycle(edges: Map<String, Set<String>>): List<String>? {
                val visiting = linkedSetOf<String>()
                val visited = mutableSetOf<String>()
                fun visit(node: String): List<String>? {
                    if (node in visiting) return (visiting.dropWhile { it != node } + node)
                    if (!visited.add(node)) return null
                    visiting += node
                    for (next in edges[node].orEmpty()) visit(next)?.let { return it }
                    visiting -= node
                    return null
                }
                for (node in edges.keys) visit(node)?.let { return it }
                return null
            }

            findCycle(productionEdges)?.let { violations += "Production dependency cycle: ${it.joinToString(" -> ")}" }
            findCycle(testEdges)?.let { violations += "Test dependency cycle: ${it.joinToString(" -> ")}" }
            if (violations.isNotEmpty()) throw GradleException(violations.joinToString("\n"))
            println("Allowed production module graph: $productionEdges")
            println("Allowed test module graph: $testEdges")
        }
    }
}

tasks.named("check") { dependsOn(graphCheck) }
