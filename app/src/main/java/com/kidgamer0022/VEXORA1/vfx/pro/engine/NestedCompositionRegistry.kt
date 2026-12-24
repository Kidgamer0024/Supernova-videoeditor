package com.kidgamer0022.VEXORA1.vfx.pro.engine

import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe snapshot registry allowing Nested Composition layers inside preview & export
 * pipelines to resolve referenced projects without circular ViewModel dependencies.
 */
object NestedCompositionRegistry {
    private val projectsById = ConcurrentHashMap<String, Project>()

    fun registerAll(projects: List<Project>) {
        projects.forEach { p -> projectsById[p.id] = p }
    }

    fun register(project: Project) {
        projectsById[project.id] = project
    }

    fun get(projectId: String): Project? = projectsById[projectId]

    fun listAll(): List<Project> = projectsById.values.sortedByDescending { it.updatedAt }
}
