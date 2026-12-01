package de.patri.ck.clipperdbx.common.model;

public abstract class InfoListItem {

  public static final int TYPE_HEADER = 0;
  public static final int TYPE_ROW = 1;

  public abstract int getType();

  public static class Header extends InfoListItem {
    public final String title;
    public final int iconRes;

    public Header(String title, int iconRes) {
        this.title = title;
        this.iconRes = iconRes;
    }

    @Override
    public int getType() {
        return TYPE_HEADER;
    }
}

  public static class Row extends InfoListItem {
    
    public final String label;
    public final String value;
    
    public Row(String label, String value) {
      this.label = label;
      this.value = value;
    }
    @Override
    public int getType() {
      return TYPE_ROW;
    }
  }

}