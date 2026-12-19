package com.company.manage.service;

import com.company.manage.common.BusinessException;
import com.company.manage.common.DateUtil;
import com.company.manage.common.DbErrorUtil;
import com.company.manage.common.TextUtil;
import com.company.manage.entity.EmploymentHistory;
import com.company.manage.form.HistoryForm;
import com.company.manage.mapper.EmploymentHistoryMapper;
import com.company.manage.vo.HistoryView;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmploymentHistoryService {

    private final EmploymentHistoryMapper historyMapper;

    public EmploymentHistoryService(EmploymentHistoryMapper historyMapper) {
        this.historyMapper = historyMapper;
    }

    public List<HistoryView> list(String q, String changeType) {
        return historyMapper.selectHistoryViews(
                TextUtil.nullIfBlank(q), TextUtil.nullIfBlank(changeType));
    }

    public void add(HistoryForm form) {
        String eno = TextUtil.trim(form.getEno());
        String dno = TextUtil.trim(form.getDno());
        String posno = TextUtil.trim(form.getPosno());
        String changeType = TextUtil.trim(form.getChangeType());
        String startDateText = TextUtil.trim(form.getStartDate());
        require(eno, "员工");
        require(dno, "部门");
        require(posno, "岗位");
        require(changeType, "变动类型");
        require(startDateText, "开始日期");

        LocalDate startDate = DateUtil.parse(startDateText, "开始日期");
        LocalDate endDate = DateUtil.parse(TextUtil.trim(form.getEndDate()), "结束日期");
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException("结束日期不能早于开始日期，请检查后重新提交。");
        }

        EmploymentHistory history = new EmploymentHistory();
        history.setEno(eno);
        history.setDno(dno);
        history.setPosno(posno);
        history.setChangeType(changeType);
        history.setStartDate(startDate);
        history.setEndDate(endDate);
        history.setRemark(TextUtil.nullIfBlank(form.getRemark()));
        try {
            historyMapper.insert(history);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(DbErrorUtil.friendlyMessage(e));
        }
    }

    private void require(String value, String label) {
        if (value == null || value.isEmpty()) {
            throw new BusinessException(label + "不能为空，请完整填写。");
        }
    }
}
