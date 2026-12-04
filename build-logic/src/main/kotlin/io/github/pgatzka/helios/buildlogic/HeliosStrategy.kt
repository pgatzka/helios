package io.github.pgatzka.helios.buildlogic

import org.jooq.codegen.DefaultGeneratorStrategy
import org.jooq.codegen.GeneratorStrategy
import org.jooq.meta.Definition
import org.jooq.meta.TableDefinition

class HeliosStrategy : DefaultGeneratorStrategy() {

    override fun getJavaClassName(definition: Definition?, mode: GeneratorStrategy.Mode?): String? {
        var name = super.getJavaClassName(definition, mode)
        if (mode == GeneratorStrategy.Mode.POJO) {
            name += "DWO"
        }
        if (mode == GeneratorStrategy.Mode.DEFAULT && definition is TableDefinition) {
            name += "Table"
        }
        return name
    }


    /*
    override fun getJavaClassName(definition: Definition, mode: Mode): String {
        val name = super.getJavaClassName(definition, mode)
        if (mode != GeneratorStrategy.Mode.POJO) return name
        return name + if (definition === secondPassTable) SECOND_SUFFIX else "DRO"
    }

     */

}
