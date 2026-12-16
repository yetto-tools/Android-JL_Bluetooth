package com.jieli.btsmart.demo;

import com.jieli.filebrowse.FileBrowseManager;

/**
 * FileSettingDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc File operation configuration example code
 * @since 2024/12/9
 */
class FileSettingDemo {

    void setFileBrowsePage() {
        int pageSize = 30; //Number of items requested per page; recommended no more than 30 per page
        //Must be set before browsing files to take effect
        FileBrowseManager.getInstance().setPageSize(pageSize);
    }
}
