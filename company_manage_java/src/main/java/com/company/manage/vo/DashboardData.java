package com.company.manage.vo;

import java.util.List;

public class DashboardData {

    private DashboardStats stats;
    private List<DepartmentRow> deptHeads;
    private List<EmployeeView> recent;
    private long maxHead;
    private String today;

    public DashboardStats getStats() { return stats; }
    public void setStats(DashboardStats stats) { this.stats = stats; }
    public List<DepartmentRow> getDeptHeads() { return deptHeads; }
    public void setDeptHeads(List<DepartmentRow> deptHeads) { this.deptHeads = deptHeads; }
    public List<EmployeeView> getRecent() { return recent; }
    public void setRecent(List<EmployeeView> recent) { this.recent = recent; }
    public long getMaxHead() { return maxHead; }
    public void setMaxHead(long maxHead) { this.maxHead = maxHead; }
    public String getToday() { return today; }
    public void setToday(String today) { this.today = today; }
}
