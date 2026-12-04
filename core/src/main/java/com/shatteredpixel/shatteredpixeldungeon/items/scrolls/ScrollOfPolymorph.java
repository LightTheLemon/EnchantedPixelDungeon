package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfConservation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.watabou.noosa.audio.Sample;

public class ScrollOfPolymorph extends Scroll {

    {
        icon = ItemSpriteSheet.Icons.SCROLL_POLYMORPH;

        bones = true;

        talentFactor = 2f;
    }

    @Override
    public void doRead() {

        RingOfConservation.detachProc(curItem, 1);
        new Flare( 5, 32 ).color( 0xFFFFFF, true ).show( curUser.sprite, 2f );
        Sample.INSTANCE.play( Assets.Sounds.READ );
        Invisibility.dispel();

        for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
            if (Dungeon.level.heroFOV[mob.pos]) {
                if (!mob.properties().contains(Char.Property.BOSS)
                    && !mob.properties().contains(Char.Property.MINIBOSS)){
                    Sheep sheep = new Sheep();
                    sheep.initialize(8);
                    sheep.pos = mob.pos;
                    mob.destroy();
                    mob.sprite.killAndErase();
                    Dungeon.level.mobs.remove(mob);
                    TargetHealthIndicator.instance.target(null);
                    GameScene.add(sheep);
                    CellEmitter.get(sheep.pos).burst(Speck.factory(Speck.WOOL), 4);
                } else {
                    Buff.affect(mob, Sleep.class);
                }
            } else {
                Buff.affect(mob, Sleep.class);
            }
        }
        setKnown();

        readAnimation();

    }

}