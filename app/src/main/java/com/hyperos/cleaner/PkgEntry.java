package com.hyperos.cleaner;

/** 列表中的一个应用/组件条目。 */
public class PkgEntry {
    public final String pkg;
    public final String label;
    public final String note;
    public final Catalog.Group group;   // 不在公开清单时为 null
    public boolean installed;           // 当前用户是否已安装（false 表示已对当前用户卸载，可恢复）
    public boolean checked;

    public PkgEntry(String pkg, String label, String note, Catalog.Group group, boolean installed) {
        this.pkg = pkg;
        this.label = label;
        this.note = note;
        this.group = group;
        this.installed = installed;
    }
}
