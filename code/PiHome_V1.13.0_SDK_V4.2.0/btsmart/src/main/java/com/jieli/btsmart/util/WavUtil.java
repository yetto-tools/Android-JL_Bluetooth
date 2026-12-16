package com.jieli.btsmart.util;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.component.utils.FileUtil;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * WavUtil
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc WAV utility class
 * @since 2025/7/1
 */
public class WavUtil {

    private static final String TAG = WavUtil.class.getSimpleName();

    private static final int RIFF_SIZE_OFFSET = 4;     // RIFF chunk size position
    private static final int DATA_SIZE_OFFSET = 40;    // data chunk size position
    private static final int WAV_HEADER_SIZE = 44;     // Standard WAV header length

    /**
     * Whether it is a WAV file
     *
     * @param path String file path
     * @return boolean result
     */
    public static boolean isWavFile(String path) {
        if (TextUtils.isEmpty(path)) return false;
        return path.endsWith(".wav") || path.endsWith(".WAV");
    }

    /**
     * Transcode PCM to WAV
     *
     * @param pcmFilePath String PCM file path
     * @param wavFilePath String WAV file path
     * @return boolean transcode result
     */
    public static boolean pcmToWav(String pcmFilePath, String wavFilePath) {
        return pcmToWav(pcmFilePath, wavFilePath, 16000, 1, 16);
    }

    /**
     * Transcode PCM to WAV
     *
     * @param pcmFilePath String PCM file path
     * @param wavFilePath String WAV file path
     * @param sampleRate  int sample rate
     * @param channels    int channel count
     * @param bitDepth    int bit depth
     * @return boolean transcode result
     */
    public static boolean pcmToWav(String pcmFilePath, String wavFilePath, int sampleRate, int channels, int bitDepth) {
        return pcmToWav(FileUtil.getBytes(pcmFilePath), wavFilePath, sampleRate, channels, bitDepth);
    }

    /**
     * Transcode PCM to WAV
     *
     * @param pcmData     byte[] PCM data
     * @param wavFilePath String WAV file path
     * @return boolean transcode result
     */
    public static boolean pcmToWav(byte[] pcmData, String wavFilePath) {
        return pcmToWav(pcmData, wavFilePath, 16000, 1, 16);
    }

    /**
     * Transcode PCM to WAV
     *
     * @param pcmData     byte[] PCM data
     * @param wavFilePath String WAV file path
     * @param sampleRate  int sample rate
     * @param channels    int channel count
     * @param bitDepth    int bit depth
     * @return boolean transcode result
     */
    public static boolean pcmToWav(byte[] pcmData, String wavFilePath, int sampleRate, int channels, int bitDepth) {
        if (null == pcmData || pcmData.length == 0 || null == wavFilePath) return false;
        //Compute WAV file parameters
        int byteRate = sampleRate * channels * bitDepth / 8;
        int blockAlign = channels * bitDepth / 8;
        int dataSize = pcmData.length;
        int totalSize = 36 + dataSize;

        FileOutputStream fos = null;
        boolean ret = false;
        try {
            fos = new FileOutputStream(wavFilePath);
            // RIFF Header
            writeString(fos, "RIFF"); // ChunkID
            writeInt(fos, totalSize);       // ChunkSize
            writeString(fos, "WAVE"); // Format

            // fmt Subchunk
            writeString(fos, "fmt ");      // Subchunk1ID
            writeInt(fos, 16);             // Subchunk1Size (fixed at 16)
            writeShort(fos, (short) 1);          // AudioFormat (1 means PCM)
            writeShort(fos, (short) channels);   // NumChannels
            writeInt(fos, sampleRate);           // SampleRate
            writeInt(fos, byteRate);             // ByteRate
            writeShort(fos, (short) blockAlign); // BlockAlign
            writeShort(fos, (short) bitDepth);   // BitsPerSample

            // data Subchunk
            writeString(fos, "data"); // Subchunk2ID
            writeInt(fos, dataSize);        // Subchunk2Size
            fos.write(pcmData);             // PCM Data
            ret = true;
        } catch (IOException e) {
            JL_Log.w(TAG, "pcmToWav", "IOException : " + e.getMessage());
        } finally {
            if (null != fos) {
                try {
                    fos.close();
                } catch (IOException ignored) {

                }
            }
        }
        return ret;
    }

    /**
     * Read PCM data from a WAV file
     *
     * @param wavFilePath String WAV file path
     * @return byte[] PCM data
     */
    public static byte[] wavToPcm(String wavFilePath) {
        if (null == wavFilePath) return new byte[0];
        FileInputStream fis = null;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            fis = new FileInputStream(wavFilePath);
            // Skip the WAV file header (first 44 bytes)
            fis.skip(44);
            // Read the remaining data (the PCM data)
            byte[] data = new byte[1024];
            int readSize;
            while ((readSize = fis.read(data)) != -1) {
                output.write(data, 0, readSize);
            }
        } catch (IOException e) {
            JL_Log.w(TAG, "wavToPcm", "IOException : " + e.getMessage());
        } finally {
            if (null != fis) {
                try {
                    fis.close();
                } catch (IOException ignored) {

                }
            }
        }
        return output.toByteArray();
    }

    public static int getWavDuration(String filePath) {
        try (RandomAccessFile file = new RandomAccessFile(filePath, "r")) {
            // Check the RIFF marker
            byte[] riff = new byte[4];
            file.read(riff);
            if (!new String(riff, 0, 4).equals("RIFF")) {
                JL_Log.w(TAG, "getWavDuration", "Not a valid WAV file");
                return 0;
            }

            // Skip the file size
            file.seek(8);

            // Check the WAVE marker
            byte[] wave = new byte[4];
            file.read(wave);
            if (!new String(wave, 0, 4).equals("WAVE")) {
                JL_Log.w(TAG, "getWavDuration", "Not a valid WAV file");
                return 0;
            }

            // Find the "fmt " chunk
            while (file.getFilePointer() < file.length()) {
                byte[] chunkId = new byte[4];
                int size = file.read(chunkId);
                if (size != chunkId.length) break;
                String chunkName = new String(chunkId, 0, 4);

                int chunkSize = Integer.reverseBytes(file.readInt());

                if (chunkName.equals("fmt ")) {
                    // Read the fmt chunk data
                    int audioFormat = Short.reverseBytes(file.readShort());
                    int numChannels = Short.reverseBytes(file.readShort());
                    int sampleRate = Integer.reverseBytes(file.readInt());
                    int byteRate = Integer.reverseBytes(file.readInt());
                    int blockAlign = Short.reverseBytes(file.readShort());
                    int bitsPerSample = Short.reverseBytes(file.readShort());

                    // Skip possible extra info
                    file.seek(file.getFilePointer() + chunkSize - 16);

                    // Find the "data" chunk
                    while (file.getFilePointer() < file.length()) {
                        byte[] dataChunkId = new byte[4];
                        file.read(dataChunkId);
                        String dataChunkName = new String(dataChunkId, 0, 4);

                        int dataSize = Integer.reverseBytes(file.readInt());

                        if (dataChunkName.equals("data")) {
                            // Compute duration (seconds)
                            float duration = (float) dataSize / byteRate;
                            return Math.round(duration);
                        } else {
                            // Skip non-data chunks
                            file.seek(file.getFilePointer() + dataSize);
                        }
                    }
                    JL_Log.w(TAG, "getWavDuration", "Data chunk not found");
                } else {
                    // Skip non-fmt chunks
                    file.seek(file.getFilePointer() + chunkSize);
                }
            }
            JL_Log.w(TAG, "getWavDuration", "Fmt chunk not found");
        } catch (Exception ignored) {

        }
        return 0;
    }

    /**
     * Merge two WAV files
     *
     * @param wavFile1       String first WAV file path
     * @param wavFile2       String second WAV file path
     * @return boolean       result
     */
    public static boolean mergeWavFiles(String wavFile1, String wavFile2) {
        RandomAccessFile targetRAF = null;
        FileInputStream sourceFIS = null;

        try {
            // 1. Open the target file in read/write mode
            targetRAF = new RandomAccessFile(wavFile1, "rw");
            if (targetRAF.length() < 44) {
                JL_Log.w(TAG, "mergeWavFiles", "WavFile1 is not a valid WAV file.\nWavFile1 : " + wavFile1);
                return false;
            }
            sourceFIS = new FileInputStream(wavFile2);
            if (sourceFIS.available() < 44) {
                JL_Log.w(TAG, "mergeWavFiles", "WavFile2 is not a valid WAV file.\nWavFile2 : " + wavFile2);
                return false;
            }

            // 2. Read the header info of both files
            byte[] headData = new byte[44];
            targetRAF.read(headData);
            WavHeader targetHeader = readWavHeader(headData);
            sourceFIS.read(headData);
            WavHeader sourceHeader = readWavHeader(headData);

            // 3. Verify the formats are compatible
            if (!targetHeader.isCompatibleWith(sourceHeader)) {
                JL_Log.w(TAG, "mergeWavFiles", "The audio parameters of the two WAV files do not match and cannot be merged.\n" +
                        "WavFile1 : " + wavFile2 + ",\n WavFile2 : " + wavFile2);
                return false;
            }

            /// 4. Compute the size of the merged data
            int newDataSize = targetHeader.dataSize + sourceHeader.dataSize;
            int newRiffSize = 36 + newDataSize; // 36 = fixed length of the RIFF header

            // 5. Move the file pointer to the end of the target file
            targetRAF.seek(targetRAF.length());

            // 6. Open the source file, skip its header, and append the audio data to the end of the target file
            sourceFIS.skip(WAV_HEADER_SIZE); // Skip the source file's WAV header

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = sourceFIS.read(buffer)) != -1) {
                targetRAF.write(buffer, 0, bytesRead);
            }

            // Move the pointer to the RIFF size position and write the new value
            targetRAF.seek(RIFF_SIZE_OFFSET);
            targetRAF.writeInt(Integer.reverseBytes(newRiffSize)); // RandomAccessFile.writeInt is big-endian, but WAV is little-endian

            // Move the pointer to the data size position and write the new value
            targetRAF.seek(DATA_SIZE_OFFSET);
            targetRAF.writeInt(Integer.reverseBytes(newDataSize));

        } catch (IOException e) {
            JL_Log.w(TAG, "mergeWavFiles", "IOException : " + e.getMessage());
            return false;
        } finally {
            if (targetRAF != null) try {
                targetRAF.close();
            } catch (IOException ignored) {

            }
            if (sourceFIS != null) try {
                sourceFIS.close();
            } catch (IOException ignored) {

            }
        }
        return true;
    }

    private static void writeInt(@NonNull OutputStream output, int value) throws IOException {
        output.write(value & 0xFF);
        output.write((value >> 8) & 0xFF);
        output.write((value >> 16) & 0xFF);
        output.write((value >> 24) & 0xFF);
    }

    private static void writeShort(@NonNull OutputStream output, short value) throws IOException {
        output.write(value & 0xFF);
        output.write((value >> 8) & 0xFF);
    }

    private static void writeString(@NonNull OutputStream output, String value) throws IOException {
        if (null == value) return;
        output.write(value.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Read WAV file header info
     */
    private static WavHeader readWavHeader(@NonNull byte[] headData) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(headData);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        WavHeader header = new WavHeader();

        byte[] buf = new byte[4];
        buffer.get(buf);
        header.riffTag = new String(buf);
        header.riffSize = buffer.getInt(); // Little-endian
        buffer.get(buf);
        header.waveTag = new String(buf);
        buffer.get(buf);
        header.fmtTag = new String(buf);
        header.fmtSize = buffer.getInt();
        header.audioFormat = buffer.getShort();
        header.numChannels = buffer.getShort();
        header.sampleRate = buffer.getInt();
        header.byteRate = buffer.getInt();
        header.blockAlign = buffer.getShort();
        header.bitsPerSample = buffer.getShort();
        buffer.get(buf);
        header.dataTag = new String(buf);
        header.dataSize = buffer.getInt();

        return header;
    }

    /**
     * WAV header info class
     */
    private static class WavHeader {
        String riffTag;
        int riffSize;
        String waveTag;
        String fmtTag;
        String dataTag;
        int fmtSize;
        short audioFormat;
        short numChannels;
        int sampleRate;
        int byteRate;
        short blockAlign;
        short bitsPerSample;
        int dataSize;

        boolean isCompatibleWith(WavHeader other) {
            return this.audioFormat == other.audioFormat &&
                    this.numChannels == other.numChannels &&
                    this.sampleRate == other.sampleRate &&
                    this.bitsPerSample == other.bitsPerSample;
        }
    }
}
