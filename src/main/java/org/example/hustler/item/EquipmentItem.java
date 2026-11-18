package org.example.hustler.item;

import org.example.hustler.entity.Player;

/**
 * Lớp trừu tượng đại diện cho trang bị (Equipment Item).
 * Tăng các chỉ số (HP, ATK, DEF, SPD) khi được trang bị và có thể tháo ra.
 */
public abstract class EquipmentItem extends Item {

    private final double bonusHp;
    private final double bonusAtk;
    private final double bonusDef;
    private final double bonusSpd;
    private boolean equipped;

    protected EquipmentItem(String id, String name, String description,
                            double bonusHp, double bonusAtk, double bonusDef, double bonusSpd,
                            double x, double y) {
        super(id, name, description, x, y, 32.0, 32.0);
        this.bonusHp = bonusHp;
        this.bonusAtk = bonusAtk;
        this.bonusDef = bonusDef;
        this.bonusSpd = bonusSpd;
        this.equipped = false;
    }

    /**
     * Ghi đè phương thức useItem: Trang bị hoặc gỡ bỏ trang bị.
     * Trang bị không bị biến mất khỏi túi đồ khi sử dụng.
     */
    @Override
    public boolean useItem(Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        if (equipped) {
            unequip(player);
        } else {
            equip(player);
        }
        return false; // Không xóa khỏi túi đồ
    }

    /**
     * Mặc trang bị lên nhân vật, cộng dồn chỉ số.
     */
    public void equip(Player player) {
        if (!equipped && player != null) {
            equipped = true;
            player.setMaxHp(player.getMaxHp() + bonusHp);
            player.setHp(player.getHp() + bonusHp);
            player.setAtk(player.getAtk() + bonusAtk);
            player.setDef(player.getDef() + bonusDef);
            player.setSpd(player.getSpd() + bonusSpd);
        }
    }

    /**
     * Tháo trang bị khỏi nhân vật, trừ bớt chỉ số đã cộng dồn.
     */
    public void unequip(Player player) {
        if (equipped && player != null) {
            equipped = false;
            player.setMaxHp(Math.max(1, player.getMaxHp() - bonusHp));
            player.setHp(Math.min(player.getHp(), player.getMaxHp()));
            player.setAtk(Math.max(0, player.getAtk() - bonusAtk));
            player.setDef(Math.max(0, player.getDef() - bonusDef));
            player.setSpd(Math.max(50, player.getSpd() - bonusSpd));
        }
    }

    @Override
    public void applyEffect(Player player) {
        // Áp dụng trang bị
        equip(player);
    }

    public double getBonusHp() {
        return bonusHp;
    }

    public double getBonusAtk() {
        return bonusAtk;
    }

    public double getBonusDef() {
        return bonusDef;
    }

    public double getBonusSpd() {
        return bonusSpd;
    }

    public boolean isEquipped() {
        return equipped;
    }
}
