package com.nopeprosonly.opensound;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.GZIPOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class SoundboardHceService extends HostApduService {
    private static final byte[] AID = {-16, 83, 78, 68, 66, 82, 68, 1};
    private static final byte[] STATUS_SUCCESS = {-112, 0};
    private static final byte[] STATUS_NOT_READY = {106, -126};
    private static final byte[] STATUS_INVALID_PARAM = {106, -122};
    private static volatile byte[] activePayload = null;
    private static volatile String activeName = null;
    private static volatile int activeType = 1;
    private static volatile int activeChunkSize = 240;
    private static volatile int activeTotalChunks = 0;
    private static volatile long activeCrc32 = 0;
    private static volatile boolean activeIsGzip = false;
    private static volatile TransferCallback activeCallback = null;

    public interface TransferCallback {
        void onChunkSent(int i, int i2);

        void onTransferCompleted();

        void onTransferError(String str);

        void onTransferStarted(String str, int i);
    }

    public static synchronized void queueTransfer(String str, byte[] bArr, int i, TransferCallback transferCallback) {
        byte[] byteArray = bArr;
        boolean z = true;
        synchronized (SoundboardHceService.class) {
            if (bArr == null || bArr.length == 0) {
                clearTransfer();
            } else {
                if (str == null) {
                    str = "Shared Sound";
                }
                activeName = str;
                activeType = i;
                activeCallback = transferCallback;
                if (i != 1) {
                    byteArray = bArr;
                    z = false;
                } else {
                    try {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        GZIPOutputStream gZIPOutputStream = new GZIPOutputStream(byteArrayOutputStream);
                        gZIPOutputStream.write(bArr);
                        gZIPOutputStream.finish();
                        byteArray = byteArrayOutputStream.toByteArray();
                        if (byteArray.length >= ((double) bArr.length) * 0.95d) {
                            byteArray = bArr;
                            z = false;
                        }
                    } catch (Throwable th) {
                        byteArray = bArr;
                        z = false;
                    }
                }
                activeIsGzip = z;
                activePayload = byteArray;
                activeChunkSize = 240;
                activeTotalChunks = ((byteArray.length + activeChunkSize) - 1) / activeChunkSize;
                CRC32 crc32 = new CRC32();
                crc32.update(bArr);
                activeCrc32 = crc32.getValue();
                AppLog.i("NFC_HCE", "Queued NFC HCE transfer: name=[" + activeName + "], type=" + i + ", originalBytes=" + bArr.length + ", payloadBytes=" + byteArray.length + ", gzip=" + z + ", chunks=" + activeTotalChunks + ", CRC32=0x" + Long.toHexString(activeCrc32));
            }
        }
    }

    public static synchronized void clearTransfer() {
        activePayload = null;
        activeName = null;
        activeCallback = null;
        activeTotalChunks = 0;
        AppLog.i("NFC_HCE", "Cleared active NFC transfer");
    }

    @Override // android.nfc.cardemulation.HostApduService
    public byte[] processCommandApdu(byte[] bArr, Bundle bundle) {
        boolean z;
        byte[] bytes;
        if (bArr == null || bArr.length < 4) {
            return STATUS_INVALID_PARAM;
        }
        int i = bArr[0] & 255;
        int i2 = bArr[1] & 255;
        if (i == 0 && i2 == 164) {
            if (bArr.length >= AID.length + 6) {
                int i3 = 0;
                while (true) {
                    if (i3 >= AID.length) {
                        z = true;
                        break;
                    }
                    if (bArr[i3 + 5] != AID[i3]) {
                        z = false;
                        break;
                    }
                    i3++;
                }
                if (z) {
                    byte[] bArr2 = activePayload;
                    if (bArr2 == null) {
                        return STATUS_NOT_READY;
                    }
                    try {
                        bytes = (activeName != null ? activeName : "Sound").getBytes("UTF-8");
                    } catch (Throwable th) {
                        bytes = (activeName != null ? activeName : "Sound").getBytes();
                    }
                    if (bytes.length > 60) {
                        bytes = Arrays.copyOf(bytes, 60);
                    }
                    ByteBuffer byteBufferAllocate = ByteBuffer.allocate(bytes.length + 20 + 2);
                    byteBufferAllocate.put(new byte[]{83, 78, 68, 78});
                    byteBufferAllocate.put((byte) 1);
                    byteBufferAllocate.put((byte) activeType);
                    byteBufferAllocate.put((byte) (activeIsGzip ? 1 : 0));
                    byteBufferAllocate.putInt(bArr2.length);
                    byteBufferAllocate.putShort((short) activeChunkSize);
                    byteBufferAllocate.putShort((short) activeTotalChunks);
                    byteBufferAllocate.putInt((int) activeCrc32);
                    byteBufferAllocate.put((byte) bytes.length);
                    byteBufferAllocate.put(bytes);
                    byteBufferAllocate.put(STATUS_SUCCESS);
                    AppLog.i("NFC_HCE", "SELECT AID MATCH! Handshaking name=[" + activeName + "], chunks=" + activeTotalChunks + ", payload=" + bArr2.length + "B");
                    TransferCallback transferCallback = activeCallback;
                    if (transferCallback != null) {
                        transferCallback.onTransferStarted(activeName, activeTotalChunks);
                    }
                    return byteBufferAllocate.array();
                }
            }
            return STATUS_NOT_READY;
        }
        if (i == 128 && i2 == 16) {
            byte[] bArr3 = activePayload;
            if (bArr3 == null) {
                return STATUS_NOT_READY;
            }
            int i4 = (bArr[3] & 255) | ((bArr[2] & 255) << 8);
            if (i4 < 0 || i4 >= activeTotalChunks) {
                return STATUS_INVALID_PARAM;
            }
            int i5 = i4 * activeChunkSize;
            int iMin = Math.min(activeChunkSize, bArr3.length - i5);
            byte[] bArr4 = new byte[iMin + 2];
            System.arraycopy(bArr3, i5, bArr4, 0, iMin);
            bArr4[iMin] = -112;
            bArr4[iMin + 1] = 0;
            AppLog.d("NFC_HCE", "GET CHUNK RX: seq=" + (i4 + 1) + "/" + activeTotalChunks + ", offset=" + i5 + ", len=" + iMin);
            TransferCallback transferCallback2 = activeCallback;
            if (transferCallback2 != null) {
                transferCallback2.onChunkSent(i4, activeTotalChunks);
                return bArr4;
            }
            return bArr4;
        }
        if (i == 128 && i2 == 32) {
            AppLog.i("NFC_HCE", "COMPLETE / ACK RX! Card transfer successful.");
            TransferCallback transferCallback3 = activeCallback;
            if (transferCallback3 != null) {
                transferCallback3.onTransferCompleted();
            }
            clearTransfer();
            return STATUS_SUCCESS;
        }
        return STATUS_INVALID_PARAM;
    }

    @Override // android.nfc.cardemulation.HostApduService
    public void onDeactivated(int i) {
        String strValueOf;
        StringBuilder sb = new StringBuilder("onDeactivated reason=");
        if (i == 0) {
            strValueOf = "LINK_LOSS";
        } else {
            strValueOf = i == 1 ? "DESELECTED" : String.valueOf(i);
        }
        AppLog.w("NFC_HCE", sb.append(strValueOf).toString());
    }
}
