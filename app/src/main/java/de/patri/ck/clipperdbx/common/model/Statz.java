package de.patri.ck.clipperdbx.common.model;

import java.io.Serializable;

public class Statz implements Serializable {

  public String items_own;
  public String sets_all;
  public String sets_own;

  public Statz(String items_own, String sets_all, String sets_own) {
    this.items_own = items_own;
    this.sets_all  = sets_all;
    this.sets_own  = sets_own;
  }

  public String getItemsOwn()  { return items_own; }
  public String getSetsAll()   { return sets_all; }
  public String getSetsOwn()   { return sets_own; }

  public void setItemsOwn(String items_own) { this.items_own = items_own; }
  public void setSetsAll(String sets_all)   { this.sets_all  = sets_all; }
  public void setSetsOwn(String sets_own)   { this.sets_own  = sets_own; }

}