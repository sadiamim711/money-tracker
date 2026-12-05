package com.studentspend.repository.projection;

import com.studentspend.entity.ExpenseCategory;

public interface CategoryTotal {

    ExpenseCategory getCategory();

    Double getTotal();
}
