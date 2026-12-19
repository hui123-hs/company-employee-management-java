package com.company.manage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.manage.entity.Employee;
import com.company.manage.mapper.EmployeeMapper;
import com.company.manage.mapper.EmploymentHistoryMapper;
import com.company.manage.vo.DashboardData;
import com.company.manage.vo.DashboardStats;
import com.company.manage.vo.DepartmentRow;
import com.company.manage.vo.EmployeeView;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DashboardService {

    private static final String[] WEEKDAYS = {"一", "二", "三", "四", "五", "六", "日"};

    private final DepartmentService departmentService;
    private final EmployeeMapper employeeMapper;
    private final EmploymentHistoryMapper historyMapper;

    public DashboardService(DepartmentService departmentService,
                            EmployeeMapper employeeMapper,
                            EmploymentHistoryMapper historyMapper) {
        this.departmentService = departmentService;
        this.employeeMapper = employeeMapper;
        this.historyMapper = historyMapper;
    }

    public DashboardData load() {
        DashboardStats stats = new DashboardStats();
        stats.setDept(departmentService.countAll());
        stats.setActive(countEmployeeStatus("在职"));
        stats.setProbation(countEmployeeStatus("试用"));
        stats.setDeparted(countEmployeeStatus("离职"));
        Long historyCount = historyMapper.selectCount(null);
        stats.setHistory(historyCount == null ? 0 : historyCount);

        List<DepartmentRow> deptHeads = departmentService.listRows();
        long maxHead = deptHeads.stream()
                .map(DepartmentRow::getHeadcount)
                .filter(h -> h != null)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        if (maxHead <= 0) {
            maxHead = 1;
        }

        List<EmployeeView> recent = employeeMapper.selectRecent();
        LocalDate today = LocalDate.now();
        String todayText = String.format("%s %s",
                DateTimeFormatter.ofPattern("yyyy年MM月dd日").format(today),
                "星期" + WEEKDAYS[today.getDayOfWeek().getValue() - 1]);

        DashboardData data = new DashboardData();
        data.setStats(stats);
        data.setDeptHeads(deptHeads);
        data.setMaxHead(maxHead);
        data.setRecent(recent);
        data.setToday(todayText);
        return data;
    }

    private long countEmployeeStatus(String status) {
        Long count = employeeMapper.selectCount(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getStatus, status));
        return count == null ? 0 : count;
    }
}
