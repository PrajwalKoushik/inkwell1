package com.tap.dao;

import com.tap.model.TagCount;
import java.util.List;

public interface TagDAO {
    /** Most used tags among published posts. */
    List<TagCount> top(int limit);
}
