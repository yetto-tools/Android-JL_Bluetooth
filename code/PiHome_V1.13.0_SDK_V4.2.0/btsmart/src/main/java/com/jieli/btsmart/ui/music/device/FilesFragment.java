package com.jieli.btsmart.ui.music.device;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.module.BaseLoadMoreModule;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.music.MusicNameInfo;
import com.jieli.bluetooth.bean.device.music.MusicStatusInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.R;
import com.jieli.btsmart.data.adapter.FileListAdapter;
import com.jieli.btsmart.data.adapter.FileRouterAdapter;
import com.jieli.btsmart.tool.playcontroller.PlayControlImpl;
import com.jieli.btsmart.ui.settings.device.DeviceControlFragment;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.btsmart.util.JL_MediaPlayerServiceManager;
import com.jieli.component.utils.HandlerManager;
import com.jieli.component.utils.ToastUtil;
import com.jieli.component.utils.ValueUtil;
import com.jieli.filebrowse.FileBrowseConstant;
import com.jieli.filebrowse.FileBrowseManager;
import com.jieli.filebrowse.bean.FileStruct;
import com.jieli.filebrowse.bean.Folder;
import com.jieli.filebrowse.bean.SDCardBean;
import com.jieli.filebrowse.interfaces.FileObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Device file browser screen
 */
public class FilesFragment extends DeviceControlFragment implements FileObserver {
    private RecyclerView rvFilePathNav;

    protected final RCSPController mRCSPController = RCSPController.getInstance();
    private FileBrowseManager mFileBrowseManager;

    private SDCardBean mSdCardBean = new SDCardBean();
    private FileListAdapter mFileListAdapter;
    private BaseLoadMoreModule mLoadMoreModule;
    private final FileRouterAdapter mFileRouterAdapter = new FileRouterAdapter();


    public void setSdCardBean(SDCardBean mSdCardBean) {
        this.mSdCardBean = mSdCardBean;
    }

    public FilesFragment() {
        // Required empty public constructor
    }

    public static FilesFragment newInstance(SDCardBean sdCardBean) {
        Bundle args = new Bundle();
        FilesFragment fragment = new FilesFragment();
        fragment.mSdCardBean = sdCardBean;
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_files, container, false);
        RecyclerView rvDeviceFiles = view.findViewById(R.id.rv_device_files);
        rvFilePathNav = view.findViewById(R.id.rv_file_path_nav);

        //Initialize the file path navigation bar
        rvFilePathNav.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false));
        rvFilePathNav.setAdapter(mFileRouterAdapter);
        mFileRouterAdapter.setOnItemClickListener((adapter, view12, position) -> handleFileRouterClick(position));
        //Initialize the file list UI
        mFileListAdapter = createFileAdapter();
        rvDeviceFiles.setAdapter(mFileListAdapter);
        rvDeviceFiles.setLayoutManager(new LinearLayoutManager(getContext()));
        mLoadMoreModule = mFileListAdapter.getLoadMoreModule();
        mLoadMoreModule.setOnLoadMoreListener(this::onLoadMoreRequested);

        //Return if there is no device
        if (mSdCardBean == null) {
            return view;
        }
        //Set the selected file
        if (mRCSPController.isDeviceConnected()) {
            mFileListAdapter.setSelected(mRCSPController.getDeviceInfo().getCurrentDevIndex()
                    , mRCSPController.getDeviceInfo().getCluster());
        }
        createEmptyView();
        mFileListAdapter.setOnItemClickListener((adapter, view1, position) -> {
            FileStruct fileStruct = mFileListAdapter.getItem(position);
            JL_Log.d(TAG, "click file item -->" + position + "\treading-->" + getFileBrowseManager().isReading());
            if (fileStruct != null && fileStruct.isFile()) {
                handleFileClick(fileStruct);
            } else {
                handleFolderClick(fileStruct);
            }
        });

        //Read the current browsing info
        initWithCurrentPath();
        mRCSPController.addBTRcspEventCallback(mBTEventCallback);
        getFileBrowseManager().addFileObserver(this);
        return view;
    }

    private FileBrowseManager getFileBrowseManager() {
        if (mFileBrowseManager == null) {
            mFileBrowseManager = FileBrowseManager.getInstance();
        }
        return mFileBrowseManager;
    }

    private void initWithCurrentPath() {
        //Get the cached data of the storage device
        Folder currentFolder = getFileBrowseManager().getCurrentReadFile(mSdCardBean);
        if (currentFolder != null) {
            refreshFileRouterView(getFileBrowseManager().getCurrentReadFile(mSdCardBean));
            mFileListAdapter.setNewInstance(currentFolder.getChildFileStructs()); //Cached file list
            //Check whether the current directory has been fully read
            if (mFileListAdapter.getData().size() < 1 && !currentFolder.isLoadFinished(false)) {
                onLoadMoreRequested(); //Not fully read; load more
            } else if (currentFolder.isLoadFinished(false)) {
                mFileListAdapter.setUseEmpty(true);
                mLoadMoreModule.loadMoreEnd(); //Fully read
            }
        }
    }


    protected FileListAdapter createFileAdapter() {
        return new FileListAdapter();
    }

    protected FileListAdapter getFileListAdapter() {
        return mFileListAdapter;
    }

    //Tap a file
    protected void handleFileClick(FileStruct fileStruct) {
        if (getFileBrowseManager().isReading()) {
            ToastUtil.showToastShort(R.string.msg_read_file_err_reading);
            return;
        }
        boolean isPlaying = JL_MediaPlayerServiceManager.getInstance().getJl_mediaPlayer().isPlaying();
        if (isPlaying) {
            JL_MediaPlayerServiceManager.getInstance().getJl_mediaPlayer().pause();
        }
        HandlerManager.getInstance().getMainHandler().postDelayed(() -> {
            if (!mRCSPController.isDeviceConnected()) return;
            getFileBrowseManager().playFile(fileStruct, mSdCardBean);
            PlayControlImpl.getInstance().updateMode(PlayControlImpl.MODE_MUSIC);//Switch to music mode
            mRCSPController.getDeviceInfo().setCurrentDevIndex(fileStruct.getDevIndex());
            mRCSPController.getDeviceInfo().setCluster(fileStruct.getCluster());
            mFileListAdapter.setSelected(fileStruct.getDevIndex(), fileStruct.getCluster());
        }, isPlaying ? 100 : 0);
    }

    //Tap a folder
    protected void handleFolderClick(FileStruct fileStruct) {
        showEmptyView(false);
        int ret = getFileBrowseManager().appenBrowse(fileStruct, mSdCardBean);
        JL_Log.i(TAG, AppUtil.formatString("appenBrowse :[%s], ret : %d", mSdCardBean, ret));
        if (ret == FileBrowseConstant.ERR_READING) {
            ToastUtil.showToastShort(R.string.msg_read_file_err_reading);
        } else if (ret == FileBrowseConstant.ERR_OFFLINE) {
            ToastUtil.showToastShort(R.string.msg_read_file_err_offline);
        } else if (ret == FileBrowseConstant.ERR_BEYOND_MAX_DEPTH) {
            ToastUtil.showToastShort(R.string.msg_read_file_err_beyond_max_depth);
        } else if (ret == FileBrowseConstant.SUCCESS) {
            mFileListAdapter.setNewInstance(new ArrayList<>());
            refreshFileRouterView(getFileBrowseManager().getCurrentReadFile(mSdCardBean));
        }
    }

    private void handleFileRouterClick(int position) {
        FileStruct fileStruct = mFileRouterAdapter.getItem(position);
        Folder current = getFileBrowseManager().getCurrentReadFile(mSdCardBean);
        if (current == null) {
            return;
        }
        //Return from the current file
        if (current.getCluster() == fileStruct.getCluster()) {
            return;
        }
        //Walk up the parent folders until the parent is the selected folder.
        while (current.getParent() != null && current.getParent().getCluster() != fileStruct.getCluster()) {
            //If the result is not checked, this may cause an infinite loop
            if(getFileBrowseManager().backBrowse(mSdCardBean, false) != FileBrowseConstant.SUCCESS) break;
            current = getFileBrowseManager().getCurrentReadFile(mSdCardBean);
        }
        //Clear the file list
        mFileListAdapter.setNewInstance(new ArrayList<>());
        getFileBrowseManager().backBrowse(mSdCardBean, true);
        refreshFileRouterView(getFileBrowseManager().getCurrentReadFile(mSdCardBean));
    }


    //Update the top navigation bar
    private void refreshFileRouterView(Folder folder) {
        if (folder == null) {
            return;
        }
        List<FileStruct> list = new ArrayList<>();
        list.add(folder);
        while (folder.getParent() != null) {
            folder = folder.getParent();
            list.add(0, folder);
        }
        JL_Log.d(TAG, "file path count-->" + list.size());
        mFileRouterAdapter.setNewInstance(list);
        rvFilePathNav.scrollToPosition(mFileRouterAdapter.getData().size() - 1);
    }


    @Override
    public void onDestroyView() {
        mRCSPController.removeBTRcspEventCallback(mBTEventCallback);
        if (mFileBrowseManager != null) {
            mFileBrowseManager.removeFileObserver(this);
            mFileBrowseManager = null;
        }
        super.onDestroyView();
    }


    @Override
    public void onFileReceiver(List<FileStruct> fileStructs) {
        JL_Log.d(TAG, "onFileReceiver :: " + fileStructs);
        if (mFileListAdapter != null && getActivity() != null && !getActivity().isDestroyed()) {
            mFileListAdapter.addData(fileStructs);
        }
    }

    @Override
    public void onFileReadStop(boolean isEnd) {
        if (isEnd) {
            mLoadMoreModule.loadMoreEnd();
        } else {
            mLoadMoreModule.loadMoreComplete();
        }
        showEmptyView(true);
    }

    @Override
    public void OnFlayCallback(boolean success) {
        if (mRCSPController.isDeviceConnected() && success) {
            mRCSPController.getDeviceMusicInfo(mRCSPController.getUsingDevice(), null);
        }
    }

    @Override
    public void onSdCardStatusChange(List<SDCardBean> onLineCards) {
    }


    protected final BTRcspEventCallback mBTEventCallback = new BTRcspEventCallback() {

        @Override
        public void onMusicNameChange(BluetoothDevice device, MusicNameInfo nameInfo) {
            if (mFileListAdapter != null && isAdded() && !isDetached()) {
                mFileListAdapter.setSelected(mFileListAdapter.getDevIndex(), nameInfo.getCluster());
            }
        }

        @Override
        public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
            JL_Log.d(TAG, "onMusicStatusChange :: " + statusInfo);
            DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(device);
            if (deviceInfo != null && deviceInfo.getDevStorageInfo() != null && deviceInfo.getDevStorageInfo().isDeviceReuse()) {
                JL_Log.d(TAG, "onMusicStatusChange :: " + mSdCardBean);
                if (statusInfo.getCurrentDev() != mSdCardBean.getDevHandler()) { //Device reused with a different handle; exit the screen
                    requireActivity().finish();
                    return;
                }
            }
            if (mFileListAdapter != null && isAdded() && !isDetached()) {
                mFileListAdapter.setSelected((byte) statusInfo.getCurrentDev(), mFileListAdapter.getSelectedCluster());
            }
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        public void onDeviceModeChange(BluetoothDevice device, int mode) {
            if (mode != AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC) {
                mFileListAdapter.notifyDataSetChanged();
            }
        }
    };

    private void onLoadMoreRequested() {
        int ret = getFileBrowseManager().loadMore(mSdCardBean); //Load more data
        if (ret == FileBrowseConstant.ERR_LOAD_FINISHED) { //All data loaded
            mLoadMoreModule.loadMoreEnd();
        } else if (ret == FileBrowseConstant.ERR_READING) { //Loading; please wait
            mLoadMoreModule.loadMoreComplete();
        } else if (ret != FileBrowseConstant.SUCCESS) { //Other error
            mLoadMoreModule.loadMoreFail();
        }
    }


    @Override
    public void onFileReadStart() {
        showEmptyView(false);
    }

    @Override
    public void onFileReadFailed(int reason) {
        mLoadMoreModule.loadMoreFail();
    }


    private void createEmptyView() {
        //Set the empty layout; an XML file can be used instead
        TextView textView = new TextView(getContext());
        textView.setText(getString(R.string.empty_folder));
        textView.setTextSize(16);
        textView.setTextColor(getResources().getColor(R.color.gray_text_5A5A5A));
        textView.setCompoundDrawablesRelativeWithIntrinsicBounds(0, R.drawable.ic_folder_img_empty, 0, 0);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(0, ValueUtil.dp2px(getContext(), 98), 0, 0);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textView.setLayoutParams(layoutParams);
        mFileListAdapter.setEmptyView(textView);
        mFileListAdapter.setUseEmpty(false);
    }


    @SuppressLint("NotifyDataSetChanged")
    private void showEmptyView(boolean show) {
        JL_Log.d(TAG, "showEmptyView--->" + show);
        if (mFileListAdapter.isUseEmpty() != show) {
            mFileListAdapter.setUseEmpty(show);
            mFileListAdapter.notifyDataSetChanged();
        }
    }
}
