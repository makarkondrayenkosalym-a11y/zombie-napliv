package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class SurvivorPerks {
    public static final int FIELD_MEDIC=0, SCAVENGER=1, REINFORCED_VEST=2, ADRENALINE=3, SECOND_WIND=4;
    public static final int TACTICAL_SPRINT=5, COMBAT_REFLEX=6, BLOOD_HARVEST=7, FIELD_SURGEON=8, WAR_PROFITEER=9;
    private static final String PREFIX="ZombieNaplivPerk_";
    private static final String SECOND_WIND_READY="ZombieNaplivSecondWindReady";
    private static final String ADRENALINE_READY="ZombieNaplivAdrenalineReady";
    private static final String TACTICAL_SPRINT_READY="ZombieNaplivTacticalSprintReady";
    private static final String COMBAT_REFLEX_READY="ZombieNaplivCombatReflexReady";
    private static final String BLOOD_HARVEST_READY="ZombieNaplivBloodHarvestReady";
    private record Perk(String id,String name,String effect,int cost,int unlockWave) {}
    private static final Perk[] PERKS={
        new Perk("FieldMedic","Полевой медик","Аптечки лечат ещё на 3 HP",350,5),
        new Perk("Scavenger","Собиратель","+20% коинов за убийства",700,10),
        new Perk("ReinforcedVest","Усиленный жилет","На 10% меньше входящего урона",1200,20),
        new Perk("Adrenaline","Адреналин","Убийство заражённого даёт Скорость I",1800,35),
        new Perk("SecondWind","Второе дыхание","Спасает от смертельного удара раз в 10 минут",2800,50),
        new Perk("TacticalSprint","Тактический рывок","Скорость II после убийства орды (кд 8 сек.)",2600,60),
        new Perk("CombatReflex","Боевые рефлексы","При низком здоровье даёт Сопротивление I (кд 30 сек.)",3400,75),
        new Perk("BloodHarvest","Кровавая жатва","Убийство заражённого восстанавливает 2 HP (кд 5 сек.)",4200,90),
        new Perk("FieldSurgeon","Полевой хирург","Аптечки лечат ещё на 4 HP и быстрее перезаряжаются",4800,100),
        new Perk("WarProfiteer","Ветеран снабжения","Ещё +20% коинов за убийства",5600,125)
    };
    public static int getPerkCount(){return PERKS.length;}
    public static String getPerkDescription(int index){
        if(index<0||index>=PERKS.length)return "";
        Perk perk=PERKS[index];
        return perk.cost()+" коинов → "+perk.name()+" — "+perk.effect()+" (открывается с волны "+perk.unlockWave()+")";
    }
    public static boolean hasPerk(Player player,int index){
        return index>=0&&index<PERKS.length&&player.getPersistentData().getBoolean(PREFIX+PERKS[index].id());
    }
    public static int getMedkitBonus(Player player){
        return (hasPerk(player,FIELD_MEDIC)?3:0)+(hasPerk(player,FIELD_SURGEON)?4:0);
    }
    public static int getMedkitCooldown(Player player){return hasPerk(player,FIELD_SURGEON)?60:100;}
    public static int applyCoinBonus(ServerPlayer player,int baseReward){
        int percent=100+(hasPerk(player,SCAVENGER)?20:0)+(hasPerk(player,WAR_PROFITEER)?20:0);
        return (baseReward*percent+99)/100;
    }
    public static boolean purchase(ServerPlayer player,int index){
        if(index<0||index>=PERKS.length){player.sendSystemMessage(Component.literal("Неизвестное улучшение."));return false;}
        Perk perk=PERKS[index]; String key=PREFIX+perk.id();
        if(player.getPersistentData().getBoolean(key)){player.sendSystemMessage(Component.literal("Это улучшение уже куплено: "+perk.name()+"."));return false;}
        int wave=HordeSavedData.get(player.serverLevel().getServer().overworld()).getEffectivePowerLevel();
        if(wave<perk.unlockWave()){
            player.sendSystemMessage(Component.literal("Улучшение «"+perk.name()+"» откроется с волны "+perk.unlockWave()+". Сейчас волна "+wave+"."));return false;
        }
        if(!CoinEconomy.trySpend(player,perk.cost())){player.sendSystemMessage(Component.literal("Не хватает коинов. Нужно: "+perk.cost()+"."));return false;}
        player.getPersistentData().putBoolean(key,true);
        player.sendSystemMessage(Component.literal("Куплено улучшение «"+perk.name()+"»: "+perk.effect()+"."));return true;
    }
    @SubscribeEvent public void onPlayerClone(PlayerEvent.Clone event){
        for(Perk perk:PERKS){String key=PREFIX+perk.id();if(event.getOriginal().getPersistentData().getBoolean(key))event.getEntity().getPersistentData().putBoolean(key,true);}
        String[] keys={SECOND_WIND_READY,ADRENALINE_READY,TACTICAL_SPRINT_READY,COMBAT_REFLEX_READY,BLOOD_HARVEST_READY};
        for(String key:keys)event.getEntity().getPersistentData().putLong(key,event.getOriginal().getPersistentData().getLong(key));
    }
    @SubscribeEvent public void onLivingHurt(LivingHurtEvent event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(hasPerk(player,REINFORCED_VEST))event.setAmount(event.getAmount()*0.90F);
        if(hasPerk(player,COMBAT_REFLEX)&&player.getHealth()<=player.getMaxHealth()*0.50F&&event.getAmount()>0.0F){
            long now=player.serverLevel().getGameTime();
            if(now>=player.getPersistentData().getLong(COMBAT_REFLEX_READY)){
                player.getPersistentData().putLong(COMBAT_REFLEX_READY,now+600L);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,0));
                player.displayClientMessage(Component.literal("БОЕВЫЕ РЕФЛЕКСЫ!"),true);
                player.serverLevel().sendParticles(ParticleTypes.CRIT,player.getX(),player.getY()+1.0D,player.getZ(),10,0.35D,0.45D,0.35D,0.03D);
            }
        }
        if(!hasPerk(player,SECOND_WIND)||event.getAmount()<player.getHealth())return;
        long now=player.serverLevel().getGameTime();
        if(now<player.getPersistentData().getLong(SECOND_WIND_READY))return;
        event.setAmount(0.0F);player.getPersistentData().putLong(SECOND_WIND_READY,now+12000L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,1));
        player.displayClientMessage(Component.literal("ВТОРОЕ ДЫХАНИЕ! Ты избежал смертельного удара."),true);
        ServerLevel level=player.serverLevel();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,player.getX(),player.getY()+1.0D,player.getZ(),28,0.45D,0.7D,0.45D,0.08D);
    }
    @SubscribeEvent public void onLivingDeath(LivingDeathEvent event){
        LivingEntity victim=event.getEntity();
        if(!(event.getSource().getEntity() instanceof ServerPlayer killer)||!victim.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG))return;
        long now=killer.serverLevel().getGameTime();
        if(hasPerk(killer,ADRENALINE)&&now>=killer.getPersistentData().getLong(ADRENALINE_READY)){
            killer.getPersistentData().putLong(ADRENALINE_READY,now+100L);killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,80,0));
        }
        if(hasPerk(killer,TACTICAL_SPRINT)&&now>=killer.getPersistentData().getLong(TACTICAL_SPRINT_READY)){
            killer.getPersistentData().putLong(TACTICAL_SPRINT_READY,now+160L);
            killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,60,1));killer.displayClientMessage(Component.literal("ТАКТИЧЕСКИЙ РЫВОК!"),true);
        }
        if(hasPerk(killer,BLOOD_HARVEST)&&now>=killer.getPersistentData().getLong(BLOOD_HARVEST_READY)&&killer.getHealth()<killer.getMaxHealth()){
            killer.getPersistentData().putLong(BLOOD_HARVEST_READY,now+100L);killer.heal(2.0F);
            killer.serverLevel().sendParticles(ParticleTypes.HEART,killer.getX(),killer.getY()+1.0D,killer.getZ(),3,0.25D,0.35D,0.25D,0.01D);
        }
    }
}
