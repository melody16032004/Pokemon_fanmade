package Battle;

import Pokemon.Pokemon;
import Pokemon.PokemonType;
import Pokemon.SpriteAnim;

import java.awt.*;

import static Battle.VFX.VFXHelper.*;
import static Battle.VFX.Type.BugVFX.*;
import static Battle.VFX.Type.DarkVFX.*;
import static Battle.VFX.Type.DragonVFX.*;
import static Battle.VFX.Type.ElectricVFX.*;
import static Battle.VFX.Type.FairyVFX.*;
import static Battle.VFX.Type.FightingVFX.*;
import static Battle.VFX.Type.FireVFX.*;
import static Battle.VFX.Type.FlyingVFX.*;
import static Battle.VFX.Type.GhostVFX.*;
import static Battle.VFX.Type.GrassVFX.*;
import static Battle.VFX.Type.GroundVFX.*;
import static Battle.VFX.Type.IceVFX.*;
import static Battle.VFX.Type.Normal.NormalStatusVFX.*;
import static Battle.VFX.Type.Normal.NormalPhysicalVFX.*;
import static Battle.VFX.Type.Normal.NormalSpecialVFX.*;
import static Battle.VFX.Type.PoisonVFX.*;
import static Battle.VFX.Type.PsychicVFX.*;
import static Battle.VFX.Type.RockVFX.*;
import static Battle.VFX.Type.SteelVFX.*;
import static Battle.VFX.Type.WaterVFX.*;

public class BattleVFX {

    public BattleVFX() {}

    /// =======================================================
    ///
    /// TỔNG ĐÀI ĐIỀU PHỐI KỸ XẢO (CHIA THEO TỪNG ID CHIÊU)
    ///
    /// =======================================================
    // Thêm tham số attackerRect và defenderRect
    public void drawProceduralVFX(BattleManager bm, Graphics2D g2, int moveId, Rectangle attackerRect, Rectangle defenderRect, int counter) {

        // 1. TÂM KẺ BỊ ĐÁNH (Dùng cho các chiêu gây sát thương)
        int defCx = defenderRect.x + defenderRect.width / 2;
        int defCy = defenderRect.y + defenderRect.height / 2;

        // 2. TÂM KẺ RA ĐÒN (Dùng cho các chiêu âm thanh, buff, múa...)
        int atkCx = attackerRect.x + attackerRect.width / 2;
        int atkCy = attackerRect.y + attackerRect.height / 2;

        Stroke oldStroke = g2.getStroke();
        Composite oldComposite = g2.getComposite();
        Color oldColor = g2.getColor();

        // Định tuyến chiêu thức
        switch (moveId) {
            case 1: // Pound (VỖ / ĐẬP)
                drawPound(g2, defCx, defCy, counter); break;
            case 2: // Karate Chop (CHẶT KARATE)
                drawKarateChop(g2, defCx, defCy, counter); break;
            case 3: // Double Slap
                drawDoubleSlap(g2, defCx, defCy, counter); break;
            case 4: // Comet Punch
                drawCometPunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 5: // Mega Punch (CÚ ĐẤM NGÀN CÂN)
                drawMegaPunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 6: // Pay Day (NGÀY PHÁT LƯƠNG / NÉM TIỀN)
                drawPayDay(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 7: // Fire Punch (CÚ ĐẤM LỬA)
                drawFirePunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 8: // Ice Punch (CÚ ĐẤM BĂNG GIÁ)
                drawIcePunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 9: // Thunder Punch (CÚ ĐẤM SẤM SÉT)
                drawThunderPunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 10: // Scratch
                drawScratch(g2, defenderRect, counter); break;
            case 11: // Vise Grip (KẸP GỌNG KÌM)
                drawViseGrip(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 12: // Guillotine (MÁY CHÉM - OHKO)
                drawGuillotine(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -13: // Razor Wind (HIỆP 1: GỒNG LỰC TẠO LỐC XOÁY)
                drawRazorWindCharge(g2, atkCx, atkCy, counter); break;
            case 13:  // Razor Wind (HIỆP 2: PHÓNG ĐAO GIÓ VÀ CHÉM)
                drawRazorWindAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 14: // Swords Dance (KIẾM VŨ)
                drawSwordsDance(g2, atkCx, atkCy, counter); break;
            case 15: // Cut (CẮT / CHÉM)
                drawCut(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 16: // Gust (CUỒNG PHONG)
                drawGust(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 17: // Wing Attack (TẤN CÔNG BẰNG CÁNH)
                drawWingAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 18: // Whirlwind (LỐC CUỐN)
                drawWhirlwind(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -19: // Fly (HIỆP 1: BAY VÚT LÊN TRỜI)
                Pokemon p1 = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                drawFlyCharge(g2, atkCx, atkCy, counter, p1); break;
            case 19:  // Fly (HIỆP 2: LAO XUỐNG TẤN CÔNG)
                Pokemon p2 = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                drawFlyAttack(g2, atkCx, atkCy, defCx, defCy, counter, p2); break;
            case 20: // Bind (TRÓI BUỘC / SIẾT CHẶT)
                drawBind(g2, defenderRect, counter); break;
            case 21: // Slam (QUẬT NGÃ / ĐẬP MẠNH)
                drawSlam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 22: // Vine Whip (ROI MÂY)
                drawVineWhip(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 23: // Stomp (GIẪM ĐẠP)
                drawStomp(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 24: // Double Kick (ĐÁ ĐÔI - MULTI-HIT)
                drawDoubleKick(g2, defenderRect, counter); break;
            case 25: // Mega Kick (CÚ ĐÁ NGÀN CÂN)
                drawMegaKick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 26: // Jump Kick (CÚ ĐÁ NHẢY)
                drawJumpKick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 27: // Rolling Kick (CÚ ĐÁ VÒNG CẦU / LĂN ĐÁ)
                drawRollingKick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 28: // Sand Attack (HẤT CÁT)
                drawSandAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 29: // Headbutt (THIẾT ĐẦU CÔNG)
                drawHeadbutt(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 30: // Horn Attack (HÚC SỪNG)
                drawHornAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 31: // Fury Attack
                drawFuryAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 32: // Horn Drill (KHOAN SỪNG - OHKO)
                drawHornDrill(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 33: // Tackle
                drawTackleImpact(g2, defCx, defCy, counter); break;
            case 34: // Body Slam (LẤY THỊT ĐÈ NGƯỜI)
                drawBodySlam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 35: // Wrap (QUẤN)
                drawWrap(g2, defenderRect, counter); break;
            case 36: // Take Down (HÚC ĐỔ / LIỀU LĨNH LĂN XẢ)
                drawTakeDown(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 37: // Thrash (NỔI ĐIÊN / ĐẬP PHÁ)
                drawThrash(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 38: // Double-Edge (CÚ LIỀU MÌNH / LƯỠI GƯƠM HAI LƯỠI)
                drawDoubleEdge(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 39: // Tail Whip (VẪY ĐUÔI)
                drawTailWhip(g2, atkCx, atkCy, counter); break;
            case 40: // Poison Sting
                drawPoisonSting(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 41: // Twineedle
                drawTwineedle(g2, counter); break;
            case 42: // Pin Missile (TÊN LỬA KIM / GAI ĐỘC)
                drawPinMissile(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 43: // Leer (LƯỜM / TRỪNG MẮT)
                drawLeer(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 44: // Bite (CẮN)
                drawBite(g2, defCx, defCy, counter); break;
            case 45: // Growl (TIẾNG GẦM GỪ)
                drawGrowl(g2, atkCx, atkCy, counter); break;
            case 46: // Roar (TIẾNG GẦM / VANG VỌNG)
                drawRoar(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 47: // Sing (HÁT)
                drawSing(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 48: // Supersonic (SIÊU ÂM)
                drawSupersonic(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 49: // Sonic Boom (QUẢ BOM ÂM THANH)
                drawSonicBoom(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 50: // Disable (VÔ HIỆU HÓA)
                drawDisable(g2, defCx, defCy, counter); break;
            case 51: // Acid
                drawAcid(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 52: // Ember
                drawEmber(g2, defCx, defCy, counter); break;
            case 53: // Flamethrower
                drawFlamethrower(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 54: // Mist (SƯƠNG MÙ)
                drawMist(g2, atkCx, atkCy, counter); break; // Chiêu tự buff nên chỉ cần tọa độ của Kẻ tấn công
            case 55: // Water Gun (SÚNG NƯỚC)
                drawWaterGun(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 56: // Hydro Pump (THỦY PHÁO)
                drawHydroPump(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 57: // Surf (LƯỚT SÓNG)
                drawSurf(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 58: // Ice Beam (TIA SÁNG BĂNG GIÁ)
                drawIceBeam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 59: // Blizzard (BÃO TUYẾT)
                drawBlizzard(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 60: // Psybeam (TIA SÁNG MA QUÁI)
                drawPsybeam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 61: // Bubble Beam (CHÙM BONG BÓNG)
                drawBubbleBeam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 62: // Aurora Beam (TIA SÁNG CỰC QUANG)
                drawAuroraBeam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -63:  // Hyper Beam (HIỆP 2: QUÁ NHIỆT, ĐỨNG THỞ THỞ DỐC)
                drawHyperBeamRecharge(g2, atkCx, atkCy, counter); break;
            case 63: // Hyper Beam (HIỆP 1: BẮN TIA HỦY DIỆT)
                drawHyperBeamAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 64: // Peck
                drawPeck(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 65: // Drill Peck (MỎ KHOAN / MỎ CHIM KHOAN)
                drawDrillPeck(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 66: // Submission (PHỤC SÁT / QUẬT NGÃ)
                drawSubmission(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 67: // Low Kick (QUÉT TRỤ)
                drawLowKick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 68: // Counter (PHẢN ĐÒN)
                drawCounter(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 69: // Seismic Toss (NÉM ĐỊA CHẤN)
                drawSeismicToss(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 70: // Strength (SỨC MẠNH TIỀM ẨN / NÉM ĐÁ TẢNG)
                drawStrength(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 71: // Absorb (HẤP THỤ)
                drawAbsorb(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 72: // Mega Drain (SIÊU HẤP THỤ)
                drawMegaDrain(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 73: // Leech Seed (HẠT GIỐNG KÝ SINH)
                drawLeechSeed(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 74: // Growth (PHÁT TRIỂN / QUANG HỢP)
                drawGrowth(g2, atkCx, atkCy, counter); break;
            case 75: // Razor Leaf (PHI TIÊU LÁ)
                drawRazorLeaf(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -76: // Solar Beam (HIỆP 1: HÚT NĂNG LƯỢNG)
                drawSolarCharge(g2, atkCx, atkCy, counter); break;
            case 76: // Solar Beam (TIA SÁNG MẶT TRỜI)
                drawSolarBeam(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 77: // Poison Powder
                drawPoisonPowder(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 78: // Stun Spore (BỘT TÊ LIỆT)
                drawStunSpore(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 79: // Sleeep Powder
                drawSleepPowder(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 80: // Petal Dance (CÁNH HOA VŨ / VŨ ĐIỆU NGÀN HOA)
                drawPetalDance(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 81: // String Shot (BẮN TƠ NHỆN)
                drawStringShot(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 82: // Dragon Rage (CƠN THỊNH NỘ CỦA RỒNG)
                drawDragonRage(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 83: // Fire Spin (VÒNG XOÁY LỬA)
                drawFireSpin(g2, atkCx, atkCy, defenderRect, counter); break;
            case 84: // Thunder Shock (GIẬT ĐIỆN)
                drawThunderShock(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 85: // Thunderbolt (100 NGÀN VOLT)
                drawThunderbolt(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 86: // Thunder Wave (SÓNG ĐIỆN)
                drawThunderWave(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 87: // Thunder (SẤM SÉT TỪ TRÊN TRỜI GIÁNG XUỐNG)
                drawThunder(g2, defCx, defCy, counter); break;
            case 88: // Rock Throw (NÉM ĐÁ)
                drawRockThrow(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 89: // Earthquake
                drawEarthquake(g2, counter); break;
            case 90: // Fissure (KHE NỨT ĐỊA NGỤC - OHKO)
                drawFissure(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -91: // Dig (HIỆP 1: CHUI XUỐNG ĐẤT)
                Pokemon digger1 = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                drawDigCharge(g2, atkCx, atkCy, counter, digger1); break;
            case 91:  // Dig (HIỆP 2: HÚC TỪ DƯỚI LÊN)
                Pokemon digger2 = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                drawDigAttack(g2, atkCx, atkCy, defCx, defCy, counter, digger2); break;
            case 92: // Toxic (KỊCH ĐỘC)
                drawToxic(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 93: // Confusion
                drawConfusion(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 94: // Psychic (SÓNG TÂM GIAO)
                drawPsychic(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 95: // Hypnosis (THÔI MIÊN)
                drawHypnosis(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 96: // Meditate (THIỀN ĐỊNH - TĂNG ATTACK)
                drawMeditate(g2, atkCx, atkCy, counter); break;
            case 97: // Agility (TỐC HÀNH / GIA TỐC)
                drawAgility(g2, atkCx, atkCy, counter); break;
            case 98: // Quick Attack (TẤN CÔNG NHANH)
                drawQuickAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 99: // Rage
                drawRage(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 100: // Teleport (DỊCH CHUYỂN TỨC THỜI)
                Pokemon teleporter = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                drawTeleport(g2, atkCx, atkCy, counter, teleporter); break;
            case 101: // Night Shade
                drawNightShade(g2, attackerRect, defenderRect, counter); break;
            case 102: // Mimic (Bắt chước)
                drawMimic(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 103: // Screech (TIẾNG THÉT)
                drawScreech(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 104: // Double Team (PHÂN THÂN)
                // Lấy ảnh của kẻ đang xuất chiêu thông qua Renderer
                SpriteAnim attackerSprite = bm.isPlayerAttackingAnim
                        ? bm.renderer.getPlayerSpriteImage()
                        : bm.renderer.getEnemySpriteImage();
                drawDoubleTeam(g2, atkCx, atkCy, counter, attackerSprite); break;
            case 105: // Recover (PHỤC HỒI)
                drawRecover(g2, atkCx, atkCy, counter); break;
            case 106: // Harden
                drawHarden(g2, atkCx, atkCy, counter); break;
            case 107: // Minimize
                drawMinimize(g2, atkCx, atkCy, counter); break;
            case 108: // Smokescreen (MÀN KHÓI)
                drawSmokescreen(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 109: // Confuse Ray (TIA SÁNG LÚ LẪN)
                drawConfuseRay(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 110: // Withdraw (THU MÌNH/MAI RÙA)
                drawWithdraw(g2, atkCx, atkCy, counter); break;
            case 111: // Defense Curl (CUỘN TRÒN)
                drawDefenseCurl(g2, atkCx, atkCy, counter); break;
            case 112: // Barrier (RÀO CHẮN)
                drawBarrier(g2, atkCx, atkCy, counter); break;
            case 113: // Light Screen (MÀN CHẮN ÁNH SÁNG)
                drawScreenVFX(g2, atkCx, atkCy, counter, moveId); break;
            case 114: // Haze
                // Lấy tọa độ trung tâm sân đấu (nằm giữa Ta và Địch)
                int screenCenterX = (atkCx + defCx) / 2;
                int screenCenterY = (atkCy + defCy) / 2;
                drawHaze(g2, screenCenterX, screenCenterY, counter); break;
            case 115: // Reflect
                drawScreenVFX(g2, atkCx, atkCy, counter, moveId); break;
            case 116: // Focus Energy (TẬP TRUNG NĂNG LƯỢNG)
                drawFocusEnergy(g2, atkCx, atkCy, counter); break;
            case -117: // Bide (HIỆP 1 & 2: GỒNG CHỊU SÁT THƯƠNG)
                drawBideCharge(g2, atkCx, atkCy, counter); break;
            case 117: // Bide (HIỆP 3: XẢ TỔNG SÁT THƯƠNG x2)
                drawBideAttack(g2, atkCx, atkCy, defCx, defCy, counter);
            case 118: // Metronome
                drawMetronome(g2, atkCx, atkCy, counter); break;
            case 119: // Mirror Move
                drawMirrorMove(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 120: // Self-Destruct
                drawMassiveExplosion(g2, atkCx, atkCy, defenderRect, counter, moveId); break;
            case 121: // Egg Bomb (BOM TRỨNG)
                drawEggBomb(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 122: // Lick (LIẾM TRỘM)
                drawLick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 123: // Smog (KHÍ ĐỘC)
                drawSmog(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 124: // Sludge
                drawSludge(g2, defCx, defCy, counter); break;
            case 125: // Bone Club (GẬY XƯƠNG)
                drawBoneClub(g2, defCx, defCy, counter); break;
            case 126: // Fire Blast (ĐẠI CHỮ BỘC)
                drawFireBlast(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 127: // Waterfall (THÁC NƯỚC)
                drawWaterfall(g2, defenderRect, counter); break;
            case 128: // Clamp (KẸP VỎ TRAI)
                drawClamp(g2, defCx, defCy, counter); break;
            case 129: // Swift (SAO CHỔI TỐC ĐỘ)
                drawSwift(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -130: // Skull Bash (HIỆP 1: THU ĐẦU LẠI VÀ GỒNG)
                drawSkullBashCharge(g2, atkCx, atkCy, counter); break;
            case 130:  // Skull Bash (HIỆP 2: PHÓNG RA HÚC ĐẦU)
                drawSkullBashAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 131: // Spike Cannon (PHÁO GAI)
                drawSpikeCannon(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 132: // Constrict (SIẾT CHẶT)
                drawConstrict(g2, defCx, defCy, counter); break;
            case 133: // Amnesia (MẤT TRÍ NHỚ)
                drawAmnesia(g2, atkCx, atkCy, counter); break;
            case 134: // Kinesis (BẺ CONG THÌA)
                drawKinesis(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 135: // Soft-Boiled (TRỨNG LUỘC LÒNG ĐÀO)
                drawSoftBoiled(g2, atkCx, atkCy, counter); break;
            case 136: // High Jump Kick (ĐÁ NHẢY CAO)
                drawHighJumpKick(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 137: // Glare
                drawGlare(g2, defCx, defCy, counter); break;
            case 138: // Dream Eater (ĂN GIẤC MƠ)
                drawDreamEater(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 139: // Poison Gas (KHÍ ĐỘC)
                drawPoisonGas(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 140: // Barrage (NÉM TRỨNG / HẠT)
                drawBarrage(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 141: // Leech Life (HÚT MÁU)
                drawLeechLife(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 142: // Lovely Kiss (NỤ HÔN NGỌT NGÀO)
                drawLovelyKiss(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case -143:
                drawSkyAttackCharge(g2, atkCx, atkCy, counter); break;
            case 143: // Sky Attack
                drawSkyAttackHit(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 144: // Transform (BIẾN HÌNH)
                drawTransform(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 145: // Bubble (BONG BÓNG)
                drawBubble(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 146: // Dizzy Punch (CÚ ĐẤM QUAY CUỒNG)
                drawDizzyPunch(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 147: // Spore (BÀO TỬ GÂY NGỦ)
                drawSpore(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 148: // Flash (CHỚP SÁNG LÀM MÙ LÒA)
                drawFlash(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 149: // Psywave (SÓNG TÂM LINH)
                drawPsywave(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 150: // Splash (TÓE NƯỚC)
                // Lấy ảnh gốc ra để ném cho hàm drawSplash múa
                Image splashImg = bm.isPlayerAttackingAnim
                        ? bm.renderer.getPlayerSpriteImage().getCurrentFrame()
                        : bm.renderer.getEnemySpriteImage().getCurrentFrame();

                bm.playerPokemon.isHidden = counter < 60;

                drawSplash(g2, atkCx, atkCy, defCx, defCy, counter, splashImg); break;
            case 151: // Acid Armor (GIÁP AXIT)
                drawAcidArmor(g2, atkCx, atkCy, counter); break;
            case 152: // Crabhammer (BÚA CUA KẸP)
                drawCrabhammer(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 153: // Explosion
                drawMassiveExplosion(g2, atkCx, atkCy, defenderRect, counter, moveId); break;
            case 154: // Fury Swipes (CÀO LIÊN HOÀN)
                drawFurySwipes(g2, defCx, defCy, counter); break;
            case 155: // Bonemerang (XƯƠNG BOOMERANG)
                drawBonemerang(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 156: // Rest (NGHỈ NGƠI)
                drawRest(g2, atkCx, atkCy, counter); break;
            case 157: // Rock Slide (ĐÁ LỞ)
                drawRockSlide(g2, defCx, defCy, counter); break;
            case 158: // Hyper Fang (RĂNG NANH SIÊU CẤP)
                drawHyperFang(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 159: // Sharpen (MÀI SẮC / TĂNG CÔNG)
                drawSharpen(g2, atkCx, atkCy, counter); break;
            case 160: // Conversion (QUÉT DỮ LIỆU ĐỔI HỆ)
                drawConversion(g2, atkCx, atkCy, counter); break;
            case 161: // Tri Attack (TAM HIỆP KÍCH)
                drawTriAttack(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 162: // Super Fang
                drawSuperFang(g2, defCx, defCy, counter); break;
            case 163: // Slash (CÀO XÉ / CHÉM)
                drawSlash(g2, defCx, defCy, counter); break;
            case 164: // Substitute (THẾ THÂN BÚP BÊ)
                // Từ frame 20 (lúc khói nổ) trở đi -> Ẩn con Pokemon gốc đi
                boolean hideNow = counter >= 20;

                // Cập nhật trạng thái tàng hình cho đúng phe đang ra đòn
                if (bm.isPlayerAttackingAnim) {
                    bm.playerPokemon.isHidden = hideNow;
                } else {
                    bm.enemyPokemon.isHidden = hideNow;
                }

                drawSubstitute(g2, atkCx, atkCy, defCx, defCy, counter);
                break;
            case 165:
                drawStruggleVFX(g2, attackerRect, defenderRect, counter); break;
            case 166: // SKETCH (PHÁC HỌA - HÚT CHIÊU)
                drawSketchVFX(g2, attackerRect, defenderRect, counter);
                break;
            case 167: // TRIPLE KICK (CÚ ĐÁ 3 LẦN LIÊN HOÀN)
                drawTripleKick(g2, defCx, defCy, counter);
                break;
            case 168: // THIEF (ĐẠO TẶC / ĂN TRỘM)
                drawThief(g2, atkCx, atkCy, defCx, defCy, counter);
                break;
            case 169: // SPIDER WEB (MẠNG NHỆN - TRÓI CHÂN)
                drawSpiderWeb(g2, atkCx, atkCy, defCx, defCy, counter);
                break;
            case 170: // MIND READER (ĐỌC TÂM TRÍ / KHÓA MỤC TIÊU)
                drawMindReader(g2, defCx, defCy, counter);
                break;
            case 171: // NIGHTMARE (ÁC MỘNG)
                drawNightmare(g2, defCx, defCy, counter);
                break;
            case 172: // FLAME WHEEL (BÁNH XE LỬA)
                drawFlameWheel(g2, atkCx, atkCy, defCx, defCy, counter);
                break;
            case 173: // SNORE (NGÁY)
                drawSnore(g2, atkCx, atkCy, defCx, defCy, counter);
                break;
            case 174: // CURSE (NGUYỀN RỦA)
                // Lấy Pokemon đang tấn công để kiểm tra hệ
                Pokemon curAttacker = bm.isPlayerAttackingAnim ? bm.playerPokemon : bm.enemyPokemon;
                boolean isGhost = (curAttacker.base.type1 == PokemonType.GHOST ||
                        curAttacker.base.type2 == PokemonType.GHOST);
                drawCurse(g2, atkCx, atkCy, defCx, defCy, counter, isGhost);
                break;
            case 175: // FLAIL (VÙNG VẪY)
                drawFlail(g2, atkCx, atkCy, defCx, defCy, counter);
                break;

            case 182: // Protect (BẢO VỆ)
                drawProtect(g2, attackerRect, counter); break;
            case 184: // Scary Face (MẶT QUỶ ĐÁNG SỢ)
                drawScaryFace(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 197: // Detect (PHÁT GIÁC)
                drawProtect(g2, attackerRect, counter); break;
            case 201: // Sandstorm
                drawWeatherCast(g2, atkCx, atkCy, counter); break;
            case 205: // Rollout (LĂN TRÒN)
                int rCount = 1;

                // Lấy số đếm combo hiện tại để scale tảng đá
                if (bm != null) {
                    if (bm.isPlayerAttackingAnim && bm.playerPokemon != null) rCount = bm.playerPokemon.rolloutCount;
                    else if (!bm.isPlayerAttackingAnim && bm.enemyPokemon != null) rCount = bm.enemyPokemon.rolloutCount;
                }
                drawRollout(g2, atkCx, atkCy, defCx, defCy, counter, rCount, moveId); break;
            case 219: // Safeguard
                drawScreenVFX(g2, atkCx, atkCy, counter, moveId); break;
            case 222: // Magnitude (ĐỊA CHẤN)
                drawMagnitude(g2, defCx, defCy, counter); break;
            case 227: // Encore (VỖ TAY YÊU CẦU LẶP LẠI)
                drawEncore(g2, defCx, defCy, counter); break;
            case 228: // Pursuit
                drawPursuit(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 229: // Rapid Spin (TỐC CỰC TOÀN - XOAY LỐC XOÁY)
                drawRapidSpin(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 230: // Sweet Scent (HƯƠNG THƠM NGỌT NGÀO)
                drawSweetScent(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 232: // Metal Claw
                drawMetalClaw(g2, defenderRect, counter); break;
            case 235: // Synthesis (TỔNG HỢP / QUANG HỢP)
                drawSynthesis(g2, atkCx, atkCy, counter); break;
            case 236: // Moonlight (ÁNH TRĂNG CHỮA LÀNH)
                drawMoonlight(g2, atkCx, atkCy, counter); break;
            case 240: // Rain Dance
                drawWeatherCast(g2, atkCx, atkCy, counter); break;
            case 241: // Sunny Day
                drawWeatherCast(g2, atkCx, atkCy, counter); break;
            case 254: // Stockpile
                drawStockpile(g2, atkCx, atkCy, counter); break;
            case 255: // Spit Up
                drawSpitUp(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 256: // Swallow
                drawSwallow(g2, atkCx, atkCy, counter); break;
            case 258: // Hail
                drawWeatherCast(g2, atkCx, atkCy, counter); break;
            case 283: // Endeavor
                drawEndeavor(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 297: // Feather Dance
                drawFeatherDance(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 301: // Ice Ball (QUẢ CẦU BĂNG)
                int iCount = 1;
                // Lấy số đếm combo hiện tại để scale tảng đá
                if (bm != null) {
                    if (bm.isPlayerAttackingAnim && bm.playerPokemon != null) iCount = bm.playerPokemon.rolloutCount;
                    else if (!bm.isPlayerAttackingAnim && bm.enemyPokemon != null) iCount = bm.enemyPokemon.rolloutCount;
                }
                drawRollout(g2, atkCx, atkCy, defCx, defCy, counter, iCount, moveId);
                break;
            case 309: // METEOR MASH (QUẢ ĐẤM THIÊN THẠCH)
                drawMeteorMash(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 310: // Astonish (KINH NGẠC / HÙ DỌA)
                drawAstonish(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 318: // Silver Wind (GIÓ BẠC / BỤI PHẤN LẤP LÁNH)
                drawSilverWind(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 322: // Cosmic Power
                drawCosmicPower(g2, atkCx, atkCy, counter); break;
            case 405: // Bug Buzz (TIẾNG VO VE / SÓNG ÂM CÔN TRÙNG)
                drawBugBuzz(g2, atkCx, atkCy, defCx, defCy, counter); break;
            case 9999: // HOẠT ẢNH SPAWN KHI BỊ KÉO RA SÂN BỞI WHIRLWIND
                drawForcedSpawn(g2, defCx, defCy, counter); break;
            default: // Hiệu ứng va chạm mặc định
                drawDefaultHit(g2, defCx, defCy, defenderRect, counter); break;
        }

        g2.setStroke(oldStroke);
        g2.setComposite(oldComposite);
        g2.setColor(oldColor);
    }


}