package at.petrak.hexcasting.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.core.Holder
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity

class OpPotionEffect(
    val effect: Holder<MobEffect>,
    val baseCost: Long,
    val allowPotency: Boolean
) : SpellAction {
    override val argc: Int
        get() = if (this.allowPotency) 3 else 2

    override fun execute(
            args: List<Iota>,
            env: CastingEnvironment
    ): SpellAction.Result {
        val target = args.getLivingEntityButNotArmorStand(env.world, 0, argc)
        val duration = args.getPositiveInt(1, argc)
        val potency = if (this.allowPotency)
            args.getIntBetween(2, 1, 127, argc)
        else 1
        env.assertEntityInRange(target)

        return SpellAction.Result(
            Spell(effect, target, duration, potency),
            this.baseCost * duration * potency * potency,
            listOf(ParticleSpray.cloud(target.position().add(0.0, target.eyeHeight / 2.0, 0.0), 1.0))
        )
    }

    private class Spell(val effect: Holder<MobEffect>, val target: LivingEntity, val duration: Int, val potency: Int) :
        RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val effectInst = MobEffectInstance(effect, duration * 20, potency - 1)
            target.addEffect(effectInst)
        }
    }
}
