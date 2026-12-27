# Vague prompt to precise prompt

Each pair shows the request as people type it (Turkish and English), the rewritten
prompt, and why each term is in it. The rewritten prompts work in Turkish too, as long
as the English term and the number stay: *"ağır vuruşta 2 tick hit-stop, sadece vuran
ve vurulan donsun"*.

The numbers assume 20 ticks per second. Add your loader and version to every prompt.

## 1. Sword skill feels weak

**Vague:** "Kılıç yeteneğinin vuruş hissi zayıf, daha güçlü hissettir." / "The sword skill
feels weak, make it more impactful."

**Precise:** *"Keep the damage. Change only feedback. On a hit: the target turns away from
the attacker for 4 ticks (hit reaction), the sound becomes two layers (dry crack now, low
tail 1 tick later at half volume). Only the third hit gets 2 ticks of hit-stop and
knockback 0.6. On a whiff play the swing sound alone. No camera shake, no new particles."*

- **Hit reaction** puts the proof on the target, where the player looks.
- **Transient and tail** gives power without volume.
- **Hit-stop on the third hit only** creates contrast.
- **Whiff** keeps the impact for real hits.
- The two bans stop the usual shake-and-particles answer.

## 2. Hammer smash

**Vague:** "Çekiçle yere vurma yeteneği ekle, çok havalı olsun." / "Add a cool hammer
ground slam."

**Precise:** *"Heavy ground slam. Startup 8 ticks: hammer raised, 2-tick hold at the top,
low creak. Active 1 tick on ground contact. Recovery 12 ticks, dash may cancel from tick 8.
Damage and one knockback impulse scale by 1 - distance / 4 inside a 4-block circle, Y at most
0.35, walls block it. Hit-stop 2 ticks on attacker and targets. Camera: 1.5° pitch dip over 4
ticks for players within 8 blocks, scaled by the vanilla effect sliders."*

- **Startup / active / recovery** is the weight.
- **Cancel window** gives a skilled way out.
- **Radial falloff** rewards position.
- **Camera kick** with degrees, ticks and radius replaces "screen shake".

## 3. Floaty knockback

**Vague:** "Düşmanlar balon gibi uçuyor." / "Enemies fly like balloons."

**Precise:** *"Find every setDeltaMovement on a target. Replace each with one
LivingEntity#knockback call on the active tick, strength 0.4 to 0.7. Nothing lifts above Y
0.4 except the uppercut, which is the only launcher (Y 0.55, horizontal 0.1). No velocity
changes on later ticks. Set hurtMarked for players."*

- **Knockback curve**: one impulse plus friction.
- **Launcher** names the single exception.

## 4. Spam

**Vague:** "Herkes tek tuşa basıp duruyor." / "Everyone just spams one key."

**Precise:** *"Do not add a longer cooldown. Add commitment: recovery 8 ticks on hit and 12 on
a whiff, 50% movement speed during both. Scale damage by the vanilla attack strength scale
and reset it after use. Recovery cancels into the dash only."*

- **Commitment** gives the press a price.
- **Attack strength scale** weakens spam with a rule players already know.
- "Do not add a longer cooldown" blocks the default answer.

## 5. Stuck and unresponsive

**Vague:** "Karakter takılıyor, tuşa basıyorum olmuyor." / "It feels clunky, my key
presses don't work."

**Precise:** *"Three changes. (1) Response time: every accepted press shows the pose and plays
a sound on the same client tick. (2) Input buffer: remember one press for 5 ticks, newest wins,
cleared on item swap. (3) Animation lock ends at tick 8 even though the clip runs to tick
16. If a press is refused, play a quiet denied click, never chat."*

- Each term covers a different cause of "clunky". Without them agents just shorten everything.

## 6. Unfair boss

**Vague:** "Boss çok haksız, kaçamıyorum." / "The boss is unfair, I can't dodge."

**Precise:** *"For each boss attack print: telegraph length, first unique cue, tracking end tick,
active ticks, punish window. Then fix: telegraph at least 12 ticks for anything over 4 hearts,
tracking stops at 60% of startup, punish window 20-40 ticks by attack size. Keep the damage."*

- **Telegraph, tracking, punish window** are the three numbers behind "unfair".
- Asking for the table first makes the problem visible before any code changes.
- Pattern and phase design: `minecraft-terms-mobs-bosses`.

## 7. Dodge roll

**Vague:** "Dark Souls gibi yuvarlanma ekle." / "Add a Dark Souls style roll."

**Precise:** *"Roll on one key, direction from movement input. 10 ticks: i-frames on ticks 1-4,
vulnerable recovery on 5-10. About 3 blocks, on the ground only. Velocity on the caster's
client, i-frames checked on the server for melee and projectiles only. Keep 40% speed at the
end. 2 charges, one back every 50 ticks."*

- **I-frames** with exact ticks, plus **recovery**, so it is a timing move.
- **Momentum carry** avoids the dead stop.
- **Client prediction / server authority** decides who does what.

## 8. Parry

**Vague:** "Parry ekle." / "Add parrying."

**Precise:** *"Parry window: first 4 ticks after right click with a sword. Success: no damage,
attacker staggers 15 ticks, 2 ticks of hit-stop, one bright metal sound. Failure: 8 ticks of
recovery. Each press within 30 ticks of the last shortens the window by 1 tick, minimum 1. Leave
vanilla shields alone; they need 5 ticks before they block."*

- **Parry window** and the spam rule make guessing worse than reading.
- **Stagger** is the reward.
- The shield line prevents a clash with vanilla.

## 9. Fast multi-hit skill that hits once

**Vague:** "10 vuruşluk kombo sadece bir kere vuruyor." / "My 10-hit flurry only deals
damage once."

**Precise:** *"This is vanilla hurt immunity: equal damage is ignored for 10 ticks after a hit.
Keep 5 visual hits at 2-tick intervals with no damage, then deal the summed damage as one event
on the last tick. Do not set invulnerableTime to 0."*

- Naming **hurt immunity** saves the agent from hunting a hitbox bug that is not there.

## 10. Screen shake everywhere

**Vague:** "Ekran çok sallanıyor ama tamamen de kalkmasın." / "Too much shake, but don't
remove it all."

**Precise:** *"Make a feedback hierarchy. Light and medium: no camera at all. Heavy: directional
camera kick, 1° for 3 ticks. Only the ultimate uses shake: trauma 1.0, squared, smooth noise on
pitch and roll, 1.5° max, gone in 5 ticks. Falloff to 0 at 8 blocks. Everything multiplies by
the vanilla sliders."*

- **Hierarchy** decides who may use the camera.
- **Kick** versus **shake** gives two tools instead of one.

## 11. Good in single player, bad on a server

**Vague:** "Sunucuda gecikmeli hissettiriyor." / "It feels laggy on the server."

**Precise:** *"Split the ability by side. Caster's client on the press tick: pose, wind-up sound,
own dash velocity (client prediction). Server: checks, damage, knockback. Trackers: pose packet,
not sent to the caster. Accept requests 2 ticks early. On reject, fade the pose in 2 ticks. Test
with two clients."*

- **Client prediction** removes the dead air.
- **Broadcast to trackers** makes it exist for others.
- **Grace window** and **reconciliation** cover the edge cases.

## 12. Boring combo

**Vague:** "Kombo sistemi yap, akıcı olsun." / "Make a fluid combo system."

**Precise:** *"Three-hit string on one key. Hit 1 and 2: startup 3, arc 100°, knockback 0.1 so the
target stays. Hit 3 is the finisher: startup 6 with a 2-tick hold (delayed attack), arc 60°, +50%
damage, knockback 0.6, 2 ticks of hit-stop. Buffer 5 ticks. The next hit is allowed from recovery
tick 2 after a hit confirm, tick 5 after a whiff. Resets after 25 idle ticks."*

- **Low early knockback** is what makes strings work at all.
- **Delayed attack** and **finisher** give it a shape.
- **Hit confirm** makes landing hits faster than missing them.

## Short lines to append to any combat prompt

- `Give all times in ticks and show a tick table before writing code.`
- `List what a light hit does NOT get.`
- `Name the one leading feedback channel for each event.`
- `Say which part runs on the caster's client, the server, and other clients.`
- `If a vanilla mechanic already does this, extend it and name it.`
