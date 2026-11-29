package id.ac.unsil.smartkebun.domain.exception;

public class LuasMelebihiKebunException extends SmartFarmException {

    public LuasMelebihiKebunException(double sisaM2, double diminta) {
        super("[BR-04] Luas diminta " + diminta + " m2 melebihi sisa luas kebun " + sisaM2 + " m2");
    }
}
