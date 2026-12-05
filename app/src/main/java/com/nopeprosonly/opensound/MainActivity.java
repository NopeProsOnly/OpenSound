package com.nopeprosonly.opensound;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Rect;
import android.hardware.Camera;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaCrypto;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.IsoDep;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.os.Vibrator;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.EncodeHintType;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.Result;
import com.google.zxing.aztec.encoder.Encoder;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.pdf417.PDF417Common;
import com.google.zxing.qrcode.QRCodeReader;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.Inflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final int REQ_PERM_CAMERA = 301;
    private static final int REQ_PERM_RECORD_AUDIO = 302;
    private static final int REQ_PICK_AUDIO = 201;
    private static final int REQ_PICK_IMAGE = 202;
    private static final int REQ_PICK_SNDPACK = 203;
    private LinearLayout gridContainer;
    private AcousticBackchannel.Receiver acousticReceiver = null;
    private AcousticBackchannel.Transmitter rxAcousticTransmitter = null;
    private boolean[] rxBlockAcked = null;
    private long[] rxLastAckTime = null;
    private int[] senderFrameBlockMap = null;
    private int senderTotalBlocks = 0;
    private boolean[] senderBlockAcked = null;
    private List<Integer> senderActiveFrameIndices = null;
    private TextView senderTvFrameInfo = null;
    private final List<SoundTile> tiles = new ArrayList();
    private MediaPlayer currentPlayer = null;
    private String currentPlayingTileId = null;
    private final Object playerLock = new Object();
    private final Set<String> selectedTileIds = new HashSet();
    private boolean isSelectionMode = false;
    private TextView tvTopTitle = null;
    private Button btnTopShare = null;
    private Button btnMenu = null;
    private Button btnSettings = null;
    private Button btnFloatingStop = null;
    private int gridColumns = 2;
    private SoundTile editingTile = null;
    private AlertDialog currentDialog = null;
    private TextView dialogTvAudio = null;
    private ImageView dialogIvPreview = null;
    private MediaPlayer dialogTestPlayer = null;
    private MediaPlayer trimPlayerInstance = null;
    private NfcAdapter nfcAdapter = null;
    private boolean isNfcSharing = false;
    private AlertDialog nfcBeamDialog = null;
    private AlertDialog incomingNfcDialog = null;
    private TextView incomingNfcTvStatus = null;
    private ProgressBar incomingNfcProgressBar = null;
    private Handler qrAnimHandler = null;
    private Runnable qrAnimRunnable = null;
    private Bitmap[] qrBitmaps = null;
    private Bitmap[] qrBwBitmaps = null;
    private Bitmap[] qrRgbBitmaps = null;
    private boolean qrIsRgbMode = false;
    private int qrCurrentFrame = 0;
    private int qrIntervalMs = 200;
    private int qrLoopCount = 1;
    private boolean qrIsPaused = false;
    private AlertDialog qrSenderDialog = null;
    private ExecutorService qrEncodePool = null;
    private AlertDialog qrScannerDialog = null;
    private Camera scannerCamera = null;
    private int currentCameraId = 0;
    private SurfaceView scannerSurfaceView = null;
    private SurfaceHolder scannerSurfaceHolder = null;
    private FrameLayout scannerFrameContainer = null;
    private ImageView scannerFocusRing = null;
    private Button scannerBtnSwitchCam = null;
    private Button scannerBtnZoom = null;
    private int[] zoomLevels = new int[1];
    private String[] zoomLabels = {"1.0x"};
    private int currentZoomIndex = 0;
    private int previewWidth = 0;
    private int previewHeight = 0;
    private byte[] rCropPlane = null;
    private byte[] gCropPlane = null;
    private byte[] bCropPlane = null;
    private final AtomicBoolean dumpFrameOnce = new AtomicBoolean(true);
    private final int[] curLumaSamples = new int[64];
    private final int[] lastDecodedLumaSamples = new int[64];
    private volatile long lastDecodeTime = 0;
    private volatile boolean hasDecodedBefore = false;
    private ExecutorService scannerExecutor = null;
    private ExecutorService channelExecutor = null;
    private final AtomicBoolean isDecodingFrame = new AtomicBoolean(false);
    private Map<DecodeHintType, Object> scannerHints = null;
    private String rxFileId = null;
    private String rxFileName = null;
    private int rxTotalChunks = 0;
    private int rxTotalBytes = 0;
    private long rxGlobalCrc = 0;
    private boolean rxIsCompressed = false;
    private byte[][] rxChunks = null;
    private byte[][][] rxParity = null;
    private int rxFecRecoveredCount = 0;
    private int rxReceivedCount = 0;
    private int rxLoopNum = 1;
    private int rxHighestSeqSeen = 0;
    private long rxFirstFrameTimeMs = 0;
    private long rxLastFrameTimeMs = 0;
    private int rxFrameCount = 0;
    private boolean rxIsFinished = false;
    private ProgressBar scannerProgressBar = null;
    private TextView scannerTvStatus = null;
    private TextView scannerTvSoundName = null;
    private TextView scannerTvProgressText = null;
    private TextView scannerTvLoops = null;
    private TextView scannerTvMissingHint = null;
    private LinearLayout scannerLayoutChips = null;
    private ImageView groupDialogIvPreview = null;
    private TextView groupDialogIconFallback = null;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        View viewFindViewById = findViewById(R.id.root_layout);
        final View viewFindViewById2 = findViewById(R.id.layout_top_bar);
        int identifier = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int dimensionPixelSize = identifier > 0 ? getResources().getDimensionPixelSize(identifier) : 0;
        if (dimensionPixelSize > 0 && viewFindViewById2 != null) {
            viewFindViewById2.setMinimumHeight(((int) ((64.0f * getResources().getDisplayMetrics().density) + 0.5f)) + dimensionPixelSize);
            viewFindViewById2.setPadding((int) ((getResources().getDisplayMetrics().density * 16.0f) + 0.5f), dimensionPixelSize, (int) ((getResources().getDisplayMetrics().density * 16.0f) + 0.5f), 0);
        }
        if (viewFindViewById != null) {
            viewFindViewById.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.nopeprosonly.opensound.MainActivity.1
                @Override // android.view.View.OnApplyWindowInsetsListener
                public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                    int systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
                    int systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
                    int systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
                    int systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
                    if (viewFindViewById2 != null && systemWindowInsetTop > 0) {
                        viewFindViewById2.setMinimumHeight(((int) ((64.0f * MainActivity.this.getResources().getDisplayMetrics().density) + 0.5f)) + systemWindowInsetTop);
                        viewFindViewById2.setPadding(systemWindowInsetLeft + ((int) ((MainActivity.this.getResources().getDisplayMetrics().density * 16.0f) + 0.5f)), systemWindowInsetTop, systemWindowInsetRight + ((int) ((MainActivity.this.getResources().getDisplayMetrics().density * 16.0f) + 0.5f)), 0);
                    }
                    view.setPadding(0, 0, 0, systemWindowInsetBottom);
                    return windowInsets;
                }
            });
        }
        try {
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        } catch (Throwable th) {
        }
        this.gridContainer = (LinearLayout) findViewById(R.id.grid_container);
        this.nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        this.tvTopTitle = (TextView) findViewById(R.id.tv_top_title);
        this.btnTopShare = (Button) findViewById(R.id.btn_share);
        this.btnMenu = (Button) findViewById(R.id.btn_menu);
        this.btnSettings = (Button) findViewById(R.id.btn_settings);
        if (this.btnTopShare != null) {
            this.btnTopShare.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.shareSelectedSounds();
                }
            });
        }
        if (this.btnSettings != null) {
            this.btnSettings.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.openSettingsPage();
                }
            });
            this.btnSettings.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.4
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        view.setAlpha(0.65f);
                        return false;
                    }
                    if (action == 1 || action == 3) {
                        view.setAlpha(1.0f);
                        return false;
                    }
                    return false;
                }
            });
        }
        if (this.btnMenu != null) {
            this.btnMenu.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showMainMenu();
                }
            });
            this.btnMenu.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.6
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        view.setAlpha(0.65f);
                        return false;
                    }
                    if (action == 1 || action == 3) {
                        view.setAlpha(1.0f);
                        return false;
                    }
                    return false;
                }
            });
        }
        this.btnFloatingStop = (Button) findViewById(R.id.btn_floating_stop);
        if (this.btnFloatingStop != null) {
            this.btnFloatingStop.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    try {
                        Vibrator vibrator = (Vibrator) MainActivity.this.getSystemService("vibrator");
                        if (vibrator != null) {
                            vibrator.vibrate(35L);
                        }
                    } catch (Throwable th2) {
                    }
                    MainActivity.this.stopAllAudio();
                }
            });
            this.btnFloatingStop.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.8
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        view.setAlpha(0.6f);
                        return false;
                    }
                    if (action == 1 || action == 3) {
                        view.setAlpha(1.0f);
                        return false;
                    }
                    return false;
                }
            });
        }
        this.scannerHints = new EnumMap(DecodeHintType.class);
        this.scannerHints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        this.scannerHints.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        this.scannerHints.put(DecodeHintType.CHARACTER_SET, "ISO-8859-1");
        AppLog.init(this);
        AppLog.dumpEnvironment(this);
        AppLog.dumpThreads();
        this.gridColumns = getGridColumns();
        loadTiles();
        AppLog.i("INIT", "Loaded " + this.tiles.size() + " sound buttons from storage. Grid columns=" + this.gridColumns);
        renderGrid();
        handleIncomingIntent(getIntent());
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.isSelectionMode) {
            exitSelectionMode();
        } else {
            super.onBackPressed();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableNfcReaderMode() {
        if (this.nfcAdapter != null && this.nfcAdapter.isEnabled()) {
            try {
                this.nfcAdapter.enableReaderMode(this, new NfcAdapter.ReaderCallback() { // from class: com.nopeprosonly.opensound.MainActivity.9
                    @Override // android.nfc.NfcAdapter.ReaderCallback
                    public void onTagDiscovered(Tag tag) {
                        MainActivity.this.handleNfcTag(tag);
                    }
                }, 129, null);
            } catch (Throwable th) {
                Log.e("Soundboard", "Failed to enable NFC reader mode", th);
            }
        }
    }

    private void disableNfcReaderMode() {
        if (this.nfcAdapter != null) {
            try {
                this.nfcAdapter.disableReaderMode(this);
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNfcTag(Tag tag) {
        final byte[] byteArray;
        IsoDep isoDep = IsoDep.get(tag);
        if (isoDep == null) {
            AppLog.w("NFC_READER", "Discovered tag does not support IsoDep (ISO 14443-4)");
            return;
        }
        long j = 0;
        long j2 = 0;
        int i = 0;
        int i2 = 0;
        AppLog.i("NFC_READER", "=======================================================");
        AppLog.i("NFC_READER", "TAG DISCOVERED! Connecting via IsoDep...");
        AppLog.i("NFC_READER", "Tag ID: " + AppLog.hex(tag.getId()));
        AppLog.i("NFC_READER", "Tech list: " + Arrays.toString(tag.getTechList()));
        try {
            isoDep.connect();
            isoDep.setTimeout(5000);
            AppLog.d("NFC_READER", "Connected! maxTransceiveLength=" + isoDep.getMaxTransceiveLength() + ", timeout=" + isoDep.getTimeout());
            byte[] bArr = {0, -92, 4, 0, 8, -16, 83, 78, 68, 66, 82, 68, 1, 0};
            AppLog.d("NFC_READER", "TX SELECT AID: " + AppLog.hex(bArr));
            byte[] bArrTransceive = isoDep.transceive(bArr);
            AppLog.d("NFC_READER", "RX SELECT AID: " + AppLog.hex(bArrTransceive));
            if (bArrTransceive == null || bArrTransceive.length < 2) {
                AppLog.w("NFC_READER", "Empty response from card");
                return;
            }
            int i3 = bArrTransceive[bArrTransceive.length - 2] & 255;
            int i4 = bArrTransceive[bArrTransceive.length - 1] & 255;
            if (i3 != 144 || i4 != 0) {
                AppLog.w("NFC_READER", "SW is not 9000 (got " + Integer.toHexString(i3) + " " + Integer.toHexString(i4) + ")");
                return;
            }
            if (bArrTransceive.length < 20 || bArrTransceive[0] != 83 || bArrTransceive[1] != 78 || bArrTransceive[2] != 68 || bArrTransceive[3] != 78) {
                AppLog.w("NFC_READER", "Magic SNDN header missing");
                return;
            }
            ByteBuffer byteBufferWrap = ByteBuffer.wrap(bArrTransceive);
            byteBufferWrap.getInt();
            byteBufferWrap.get();
            final int i5 = byteBufferWrap.get() & 255;
            boolean z = (byteBufferWrap.get() & 255) == 1;
            int i6 = byteBufferWrap.getInt();
            int i7 = byteBufferWrap.getShort() & 65535;
            i2 = byteBufferWrap.getShort() & 65535;
            final int totalChunks = i2;
            long j3 = 4294967295L & ((long) byteBufferWrap.getInt());
            byte[] bArr2 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr2);
            final String str = new String(bArr2, "UTF-8");
            AppLog.i("NFC_READER", "Handshake parsed: name=[" + str + "], payloadLen=" + i6 + "B, chunks=" + i2 + ", chunkSize=" + i7 + ", gzip=" + z + ", CRC32=0x" + Long.toHexString(j3));
            runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.10
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.showIncomingNfcTransfer(str, totalChunks);
                }
            });
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(i6);
            int i8 = 0;
            long j4 = 0;
            while (i8 < i2) {
                try {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (j4 == 0) {
                        AppLog.i("NFC_READER", "FIRST CHUNK TRANSFER STARTED at " + jCurrentTimeMillis + " ms");
                        j2 = jCurrentTimeMillis;
                        j4 = jCurrentTimeMillis;
                    }
                    byte[] bArrTransceive2 = isoDep.transceive(new byte[]{-128, 16, (byte) (i8 >> 8), (byte) (i8 & 255), 0});
                    long jCurrentTimeMillis2 = System.currentTimeMillis();
                    long j5 = jCurrentTimeMillis2 - jCurrentTimeMillis;
                    long j6 = jCurrentTimeMillis2 - j2;
                    long j7 = jCurrentTimeMillis2 - j4;
                    if (bArrTransceive2 == null || bArrTransceive2.length < 2) {
                        throw new IOException("Failed reading chunk " + i8);
                    }
                    int i9 = bArrTransceive2[bArrTransceive2.length - 2] & 255;
                    int i10 = bArrTransceive2[bArrTransceive2.length - 1] & 255;
                    if (i9 != 144 || i10 != 0) {
                        throw new IOException("Chunk error status: " + Integer.toHexString(i9) + " " + Integer.toHexString(i10));
                    }
                    int length = bArrTransceive2.length - 2;
                    byteArrayOutputStream.write(bArrTransceive2, 0, length);
                    i++;
                    AppLog.d("NFC_READER", "INCOMING CHUNK " + (i8 + 1) + "/" + i2 + " (" + length + "B): latency=" + j5 + "ms, Δprev=" + j6 + "ms, Δstart=" + j7 + "ms");
                    final int chunkIndex = i8;
                    runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.11
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.updateIncomingNfcProgress(chunkIndex + 1, totalChunks);
                        }
                    });
                    i8++;
                    j2 = jCurrentTimeMillis2;
                } catch (Throwable th4) {
                    j = j4;
                    AppLog.e("NFC_READER", "NFC transfer error: " + th4.getMessage(), th4);
                    if (j > 0) {
                        long jCurrentTimeMillis3 = System.currentTimeMillis() - j;
                        AppLog.w("NFC_READER", "Time from FIRST CHUNK to CANCEL/ERROR: " + jCurrentTimeMillis3 + " ms (" + String.format(Locale.US, "%.3f", Double.valueOf(jCurrentTimeMillis3 / 1000.0d)) + "s). Received: " + i + "/" + i2);
                    }
                    runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.13
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.dismissIncomingNfcDialog();
                        }
                    });
                    return;
                }
            }
            try {
                isoDep.transceive(new byte[]{-128, 32, 0, 0, 0});
            } catch (Throwable th6) {
            }
            long jCurrentTimeMillis4 = System.currentTimeMillis() - j4;
            double d = jCurrentTimeMillis4 / 1000.0d;
            double d2 = (i6 <= 0 || d <= 0.0d) ? 0.0d : (((double) i6) / 1024.0d) / d;
            AppLog.i("NFC_READER", "=======================================================");
            AppLog.i("NFC_READER", "NFC CHUNKS TRANSFER COMPLETE!");
            AppLog.i("NFC_READER", "Time from FIRST CHUNK to LAST CHUNK: " + jCurrentTimeMillis4 + " ms (" + String.format(Locale.US, "%.3f", Double.valueOf(d)) + " seconds)");
            AppLog.i("NFC_READER", "Received " + i + "/" + i2 + " chunks (" + i6 + " bytes). Average Speed: " + String.format(Locale.US, "%.2f", Double.valueOf(d2)) + " KB/s");
            AppLog.i("NFC_READER", "=======================================================");
            byte[] byteArray2 = byteArrayOutputStream.toByteArray();
            if (z) {
                GZIPInputStream gZIPInputStream = new GZIPInputStream(new ByteArrayInputStream(byteArray2));
                ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
                byte[] bArr3 = new byte[4096];
                while (true) {
                    int i11 = gZIPInputStream.read(bArr3);
                    if (i11 <= 0) {
                        break;
                    } else {
                        byteArrayOutputStream2.write(bArr3, 0, i11);
                    }
                }
                byteArray = byteArrayOutputStream2.toByteArray();
                AppLog.i("NFC_READER", "Decompressed gzip: " + byteArray2.length + " -> " + byteArray.length + " bytes");
            } else {
                byteArray = byteArray2;
            }
            CRC32 crc32 = new CRC32();
            crc32.update(byteArray);
            if (crc32.getValue() != j3) {
                throw new IOException("CRC32 mismatch! Expected: 0x" + Long.toHexString(j3) + ", got: 0x" + Long.toHexString(crc32.getValue()));
            }
            AppLog.i("NFC_READER", "CRC32 verified successfully: 0x" + Long.toHexString(j3));
            runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.12
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.handleNfcReceivedData(str, byteArray, i5);
                }
            });
        } catch (Throwable th8) {
            AppLog.e("NFC_READER", "NFC reader error: " + th8.getMessage(), th8);
            runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.14
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.dismissIncomingNfcDialog();
                }
            });
        } finally {
            try {
                isoDep.close();
            } catch (Throwable th10) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNfcReceivedData(String str, byte[] bArr, int i) {
        dismissIncomingNfcDialog();
        vibratePhone(400L);
        if (i == 2) {
            importSndpackStream(new ByteArrayInputStream(bArr), str);
            return;
        }
        try {
            File file = new File(getFilesDir(), "sounds");
            file.mkdirs();
            File file2 = new File(file, "sound_" + System.currentTimeMillis() + ((bArr.length > 4 && bArr[0] == 82 && bArr[1] == 73 && bArr[2] == 70 && bArr[3] == 70) ? ".wav" : ".dat"));
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(bArr);
            fileOutputStream.close();
            this.tiles.add(new SoundTile(String.valueOf(System.currentTimeMillis()), str, "file", "", file2.getAbsolutePath(), ""));
            saveTiles();
            renderGrid();
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showIncomingNfcTransfer(String str, int i) {
        if (this.incomingNfcDialog == null || !this.incomingNfcDialog.isShowing()) {
            View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_nfc_transfer, (ViewGroup) null);
            TextView textView = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_title);
            TextView textView2 = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_subtitle);
            TextView textView3 = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_item_name);
            this.incomingNfcTvStatus = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_status);
            this.incomingNfcProgressBar = (ProgressBar) viewInflate.findViewById(R.id.dialog_nfc_progress);
            Button button = (Button) viewInflate.findViewById(R.id.dialog_nfc_btn_cancel);
            textView.setText("📶 Receiving Sound via NFC");
            textView2.setText("Keep phones together until complete");
            textView3.setText("Incoming: [" + str + "]");
            this.incomingNfcTvStatus.setText("Receiving chunks...");
            this.incomingNfcProgressBar.setMax(i);
            this.incomingNfcProgressBar.setProgress(0);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(viewInflate);
            builder.setCancelable(false);
            this.incomingNfcDialog = builder.create();
            button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.14
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.dismissIncomingNfcDialog();
                }
            });
            this.incomingNfcDialog.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateIncomingNfcProgress(int i, int i2) {
        if (this.incomingNfcProgressBar != null) {
            this.incomingNfcProgressBar.setMax(i2);
            this.incomingNfcProgressBar.setProgress(i);
        }
        if (this.incomingNfcTvStatus != null) {
            this.incomingNfcTvStatus.setText("Receiving: " + ((i * 100) / Math.max(1, i2)) + "% (" + i + "/" + i2 + ")");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissIncomingNfcDialog() {
        if (this.incomingNfcDialog != null) {
            try {
                this.incomingNfcDialog.dismiss();
            } catch (Throwable th) {
            }
            this.incomingNfcDialog = null;
        }
        this.incomingNfcTvStatus = null;
        this.incomingNfcProgressBar = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showNfcBeamDialog(String str, byte[] bArr, int i) {
        if (this.nfcAdapter != null) {
            if (!this.nfcAdapter.isEnabled()) {
                new AlertDialog.Builder(this).setTitle("NFC is Disabled").setMessage("Please enable NFC in system settings to share sounds via NFC.").setPositiveButton("Settings", new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.15
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i2) {
                        try {
                            MainActivity.this.startActivity(new Intent("android.settings.NFC_SETTINGS"));
                        } catch (Throwable th) {
                        }
                    }
                }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
                return;
            }
            this.isNfcSharing = true;
            disableNfcReaderMode();
            View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_nfc_transfer, (ViewGroup) null);
            TextView textView = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_title);
            TextView textView2 = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_subtitle);
            TextView textView3 = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_item_name);
            final TextView textView4 = (TextView) viewInflate.findViewById(R.id.dialog_nfc_tv_status);
            final ProgressBar progressBar = (ProgressBar) viewInflate.findViewById(R.id.dialog_nfc_progress);
            Button button = (Button) viewInflate.findViewById(R.id.dialog_nfc_btn_cancel);
            textView.setText("📶 NFC Sound Beam");
            textView2.setText("Hold phones back-to-back");
            textView3.setText("[" + str + "] (" + (bArr.length > 1024 ? String.valueOf(bArr.length / AcousticBackchannel.WINDOW_SIZE) + " KB" : String.valueOf(bArr.length) + " bytes") + ")");
            textView4.setText("Waiting for receiving phone to tap...");
            progressBar.setProgress(0);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(viewInflate);
            builder.setCancelable(false);
            final AlertDialog alertDialogCreate = builder.create();
            this.nfcBeamDialog = alertDialogCreate;
            button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.16
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                }
            });
            alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.nopeprosonly.opensound.MainActivity.17
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialogInterface) {
                    SoundboardHceService.clearTransfer();
                    MainActivity.this.isNfcSharing = false;
                    MainActivity.this.nfcBeamDialog = null;
                    MainActivity.this.enableNfcReaderMode();
                }
            });
            SoundboardHceService.queueTransfer(str, bArr, i, new SoundboardHceService.TransferCallback() { // from class: com.nopeprosonly.opensound.MainActivity.18
                @Override // com.nopeprosonly.opensound.SoundboardHceService.TransferCallback
                public void onTransferStarted(final String str2, final int i2) {
                    MainActivity mainActivity = MainActivity.this;
                    final TextView textView5 = textView4;
                    final ProgressBar progressBar2 = progressBar;
                    mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.18.1
                        @Override // java.lang.Runnable
                        public void run() {
                            textView5.setText("Beaming [" + str2 + "] to peer phone...");
                            progressBar2.setMax(i2);
                            progressBar2.setProgress(0);
                        }
                    });
                }

                @Override // com.nopeprosonly.opensound.SoundboardHceService.TransferCallback
                public void onChunkSent(final int i2, final int i3) {
                    MainActivity mainActivity = MainActivity.this;
                    final ProgressBar progressBar2 = progressBar;
                    final TextView textView5 = textView4;
                    mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.18.2
                        @Override // java.lang.Runnable
                        public void run() {
                            progressBar2.setMax(i3);
                            progressBar2.setProgress(i2 + 1);
                            textView5.setText("Beaming: " + (((i2 + 1) * 100) / Math.max(1, i3)) + "% (" + (i2 + 1) + "/" + i3 + ")");
                        }
                    });
                }

                @Override // com.nopeprosonly.opensound.SoundboardHceService.TransferCallback
                public void onTransferCompleted() {
                    MainActivity mainActivity = MainActivity.this;
                    final ProgressBar progressBar2 = progressBar;
                    final TextView textView5 = textView4;
                    final AlertDialog alertDialog = alertDialogCreate;
                    mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.18.3
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.vibratePhone(200L);
                            progressBar2.setProgress(progressBar2.getMax());
                            textView5.setText("✓ Sent successfully via NFC!");
                            textView5.setTextColor(-8271996);
                            Handler handler = new Handler(Looper.getMainLooper());
                            final AlertDialog alertDialog2 = alertDialog;
                            handler.postDelayed(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.18.3.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (alertDialog2.isShowing()) {
                                        alertDialog2.dismiss();
                                    }
                                }
                            }, 1200L);
                        }
                    });
                }

                @Override // com.nopeprosonly.opensound.SoundboardHceService.TransferCallback
                public void onTransferError(final String str2) {
                    MainActivity mainActivity = MainActivity.this;
                    final TextView textView5 = textView4;
                    mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.18.4
                        @Override // java.lang.Runnable
                        public void run() {
                            textView5.setText("Transfer interrupted: " + str2);
                            textView5.setTextColor(-1739917);
                        }
                    });
                }
            });
            alertDialogCreate.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareSelectedSoundsViaNfc() {
        byte[] audioBytesForTile;
        byte[] fileBytes;
        SoundTile next;
        byte[] audioBytesForTile2;
        if (!this.selectedTileIds.isEmpty()) {
            if (this.selectedTileIds.size() == 1) {
                String next2 = this.selectedTileIds.iterator().next();
                Iterator<SoundTile> it = this.tiles.iterator();
                do {
                    if (!it.hasNext()) {
                        next = null;
                        break;
                    }
                    next = it.next();
                } while (!next.id.equals(next2));
                if (next != null && (audioBytesForTile2 = getAudioBytesForTile(next)) != null && audioBytesForTile2.length > 0) {
                    showNfcBeamDialog(next.name, audioBytesForTile2, 1);
                    return;
                }
                return;
            }
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
                JSONArray jSONArray = new JSONArray();
                int i = 0;
                for (SoundTile soundTile : this.tiles) {
                    if (this.selectedTileIds.contains(soundTile.id) && (audioBytesForTile = getAudioBytesForTile(soundTile)) != null) {
                        String str = "audio_" + i + ".dat";
                        zipOutputStream.putNextEntry(new ZipEntry(str));
                        zipOutputStream.write(audioBytesForTile);
                        zipOutputStream.closeEntry();
                        String str2 = "";
                        if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty() && new File(soundTile.imagePath).exists() && (fileBytes = readFileBytes(new File(soundTile.imagePath))) != null && fileBytes.length > 0) {
                            str2 = "image_" + i + ".dat";
                            zipOutputStream.putNextEntry(new ZipEntry(str2));
                            zipOutputStream.write(fileBytes);
                            zipOutputStream.closeEntry();
                        }
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("id", soundTile.id);
                        jSONObject.put("name", soundTile.name);
                        jSONObject.put("audioType", "file");
                        jSONObject.put("audioEntry", str);
                        jSONObject.put("imageEntry", str2);
                        jSONArray.put(jSONObject);
                        i++;
                    }
                }
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("version", 1);
                jSONObject2.put("packName", "Soundpack (" + i + " sounds)");
                jSONObject2.put("tiles", jSONArray);
                zipOutputStream.putNextEntry(new ZipEntry("manifest.json"));
                zipOutputStream.write(jSONObject2.toString(2).getBytes("UTF-8"));
                zipOutputStream.closeEntry();
                zipOutputStream.finish();
                showNfcBeamDialog("Soundpack (" + i + " sounds)", byteArrayOutputStream.toByteArray(), 2);
            } catch (Throwable th) {
            }
        }
    }

    private byte[] readFileBytes(File file) {
        byte[] byteArray = null;
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int i = fileInputStream.read(bArr);
                if (i != -1) {
                    byteArrayOutputStream.write(bArr, 0, i);
                } else {
                    fileInputStream.close();
                    byteArray = byteArrayOutputStream.toByteArray();
                    return byteArray;
                }
            }
        } catch (Throwable th) {
            return byteArray;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void vibratePhone(long j) {
        try {
            Vibrator vibrator = (Vibrator) getSystemService("vibrator");
            if (vibrator != null) {
                vibrator.vibrate(j);
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSelectionUi() {
        int size = this.selectedTileIds.size();
        if (this.tvTopTitle != null) {
            if (size > 0) {
                this.tvTopTitle.setText("OpenSound (" + size + ")");
            } else {
                this.tvTopTitle.setText("OpenSound");
            }
        }
        if (this.btnTopShare != null) {
            this.btnTopShare.setVisibility(size > 0 ? 0 : 8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enterSelectionMode(String str) {
        this.isSelectionMode = true;
        this.selectedTileIds.clear();
        if (str != null) {
            this.selectedTileIds.add(str);
        }
        updateSelectionUi();
        renderGrid();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exitSelectionMode() {
        this.isSelectionMode = false;
        this.selectedTileIds.clear();
        updateSelectionUi();
        renderGrid();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleTileSelection(String str) {
        if (this.selectedTileIds.contains(str)) {
            this.selectedTileIds.remove(str);
        } else {
            this.selectedTileIds.add(str);
        }
        if (this.selectedTileIds.isEmpty()) {
            this.isSelectionMode = false;
        }
        updateSelectionUi();
        renderGrid();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleSelectAll() {
        if (this.selectedTileIds.size() == this.tiles.size()) {
            this.selectedTileIds.clear();
            this.isSelectionMode = false;
        } else {
            this.isSelectionMode = true;
            this.selectedTileIds.clear();
            Iterator<SoundTile> it = this.tiles.iterator();
            while (it.hasNext()) {
                this.selectedTileIds.add(it.next().id);
            }
        }
        updateSelectionUi();
        renderGrid();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMainMenu() {
        boolean z = this.isSelectionMode || !this.selectedTileIds.isEmpty();
        int size = this.selectedTileIds.size();
        int size2 = this.tiles.size();
        ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        if (z) {
            if (size == size2 && size2 > 0) {
                arrayList.add("☐  Deselect All");
            } else {
                arrayList.add("☑  Select All (" + size2 + ")");
            }
            arrayList2.add(1);
            arrayList.add("✕  Clear Selection");
            arrayList2.add(2);
            arrayList.add("🔗  Share Sound Pack (" + size + " selected)");
            arrayList2.add(3);
            arrayList.add("📶  Share via NFC (" + size + " selected)");
            arrayList2.add(11);
            arrayList.add("🗑  Delete (" + size + " selected)");
            arrayList2.add(4);
            arrayList.add("➕  Add Sound Tile");
            arrayList2.add(7);
            arrayList.add("⚙  Grid Settings (" + this.gridColumns + " in a row)");
            arrayList2.add(13);
            arrayList.add("📷  Scan Optical QR");
            arrayList2.add(8);
            arrayList.add("📂  Import .sndpack...");
            arrayList2.add(10);
            arrayList.add("📋  Diagnostic Logs & System State");
            arrayList2.add(12);
        } else {
            arrayList.add("☑  Select Sounds...");
            arrayList2.add(5);
            arrayList.add("☑  Select All (" + size2 + " sounds)");
            arrayList2.add(6);
            arrayList.add("➕  Add Sound Tile");
            arrayList2.add(7);
            arrayList.add("⚙  Grid Settings (" + this.gridColumns + " in a row)");
            arrayList2.add(13);
            arrayList.add("📷  Scan Optical QR");
            arrayList2.add(8);
            arrayList.add("📂  Import .sndpack...");
            arrayList2.add(10);
            arrayList.add("📋  Diagnostic Logs & System State");
            arrayList2.add(12);
        }
        new AlertDialog.Builder(this).setTitle(z ? "Selection Menu (" + size + " selected)" : "Soundboard Menu").setItems((CharSequence[]) arrayList.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.19
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                switch (((Integer) arrayList2.get(i)).intValue()) {
                    case 1:
                        MainActivity.this.toggleSelectAll();
                        break;
                    case 2:
                        MainActivity.this.exitSelectionMode();
                        break;
                    case PDF417Common.MIN_ROWS_IN_BARCODE /* 3 */:
                        MainActivity.this.shareSelectedSounds();
                        break;
                    case 4:
                        MainActivity.this.deleteSelectedTiles();
                        break;
                    case 5:
                        MainActivity.this.enterSelectionMode(null);
                        break;
                    case 6:
                        MainActivity.this.selectedTileIds.clear();
                        MainActivity.this.isSelectionMode = true;
                        Iterator it = MainActivity.this.tiles.iterator();
                        while (it.hasNext()) {
                            MainActivity.this.selectedTileIds.add(((SoundTile) it.next()).id);
                        }
                        MainActivity.this.updateSelectionUi();
                        MainActivity.this.renderGrid();
                        break;
                    case 7:
                        MainActivity.this.addNewTile();
                        break;
                    case 8:
                        MainActivity.this.checkCameraAndOpenScanner();
                        break;
                    case 9:
                        MainActivity.this.stopAllAudio();
                        break;
                    case 10:
                        MainActivity.this.openSndpackPicker();
                        break;
                    case 11:
                        MainActivity.this.shareSelectedSoundsViaNfc();
                        break;
                    case 12:
                        MainActivity.this.showLogsDialog();
                        break;
                    case 13:
                        MainActivity.this.openSettingsPage();
                        break;
                }
            }
        }).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLogsDialog() {
        AppLog.d("UI", "Opening Diagnostic Logs Dialog");
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_logs, (ViewGroup) null);
        final TextView textView = (TextView) viewInflate.findViewById(R.id.dialog_logs_tv_content);
        final ScrollView scrollView = (ScrollView) viewInflate.findViewById(R.id.dialog_logs_scroll);
        Button button = (Button) viewInflate.findViewById(R.id.dialog_logs_btn_share);
        Button button2 = (Button) viewInflate.findViewById(R.id.dialog_logs_btn_copy);
        Button button3 = (Button) viewInflate.findViewById(R.id.dialog_logs_btn_dump);
        Button button4 = (Button) viewInflate.findViewById(R.id.dialog_logs_btn_clear);
        Button button5 = (Button) viewInflate.findViewById(R.id.dialog_logs_btn_close);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setView(viewInflate).create();
        final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.20
            @Override // java.lang.Runnable
            public void run() {
                textView.setText(AppLog.getFullReport(MainActivity.this));
                ScrollView scrollView2 = scrollView;
                final ScrollView scrollView3 = scrollView;
                scrollView2.post(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.20.1
                    @Override // java.lang.Runnable
                    public void run() {
                        scrollView3.fullScroll(130);
                    }
                });
            }
        };
        runnable.run();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.shareLogFile();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ClipboardManager clipboardManager = (ClipboardManager) MainActivity.this.getSystemService("clipboard");
                if (clipboardManager != null) {
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("Soundboard Diagnostic Report", AppLog.getFullReport(MainActivity.this)));
                }
            }
        });
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppLog.dumpEnvironment(MainActivity.this);
                AppLog.dumpThreads();
                runnable.run();
            }
        });
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.24
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppLog.clear();
                textView.setText("Logs cleared.");
            }
        });
        button5.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                alertDialogCreate.dismiss();
            }
        });
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareLogFile() {
        AppLog.i("EXPORT", "User requested sharing diagnostic log file via system share sheet");
        File fileSaveReport = AppLog.saveReport(this);
        if (fileSaveReport != null && fileSaveReport.exists() && fileSaveReport.length() != 0) {
            try {
                Uri uriForFile = SoundpackFileProvider.getUriForFile(fileSaveReport);
                Intent intent = new Intent("android.intent.action.SEND");
                intent.setType("text/plain");
                intent.putExtra("android.intent.extra.STREAM", uriForFile);
                intent.putExtra("android.intent.extra.SUBJECT", "Soundboard Diagnostic & Telemetry Report");
                intent.putExtra("android.intent.extra.TEXT", "Detailed diagnostic report, active thread dumps, system environment, and event telemetry from Soundboard.");
                intent.addFlags(1);
                startActivity(Intent.createChooser(intent, "Share Diagnostic Logs via..."));
            } catch (Throwable th) {
                AppLog.e("EXPORT", "Failed to launch share sheet for logs", th);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteSelectedTiles() {
        if (!this.selectedTileIds.isEmpty()) {
            int size = this.selectedTileIds.size();
            new AlertDialog.Builder(this).setTitle("Delete " + size + " Sounds?").setMessage("Are you sure you want to delete the " + size + " selected sound tiles? Their custom audio and artwork files will be removed.").setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.26
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.stopAllAudio();
                    ArrayList arrayList = new ArrayList();
                    for (SoundTile soundTile : MainActivity.this.tiles) {
                        if (MainActivity.this.selectedTileIds.contains(soundTile.id)) {
                            arrayList.add(soundTile);
                            if ("file".equals(soundTile.audioType) && soundTile.audioPath != null && !soundTile.audioPath.isEmpty()) {
                                try {
                                    new File(soundTile.audioPath).delete();
                                } catch (Throwable th) {
                                }
                            }
                            if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty()) {
                                new File(soundTile.imagePath).delete();
                            }
                        }
                    }
                    MainActivity.this.tiles.removeAll(arrayList);
                    MainActivity.this.saveTiles();
                    MainActivity.this.exitSelectionMode();
                }
            }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareSelectedSounds() {
        String strReplace;
        if (!this.selectedTileIds.isEmpty()) {
            ArrayList<SoundTile> arrayList = new ArrayList<>();
            for (SoundTile soundTile : this.tiles) {
                if (this.selectedTileIds.contains(soundTile.id)) {
                    arrayList.add(soundTile);
                }
            }
            if (arrayList.size() == 1) {
                strReplace = arrayList.get(0).name.replaceAll("[^a-zA-Z0-9_ -]", "").trim().replace(' ', '_');
                if (strReplace.isEmpty()) {
                    strReplace = "sound_" + arrayList.get(0).id;
                }
            } else {
                strReplace = "SoundPack_" + arrayList.size() + "_sounds_" + (System.currentTimeMillis() % 100000);
            }
            executePackCreationAndShare(strReplace, arrayList);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executePackCreationAndShare(final String str, final List<SoundTile> list) {
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("Creating .sndpack...").setMessage("Packing " + list.size() + " sound" + (list.size() == 1 ? "" : "s") + " into " + str + ".sndpack...").setCancelable(false).create();
        try {
            alertDialogCreate.show();
        } catch (Throwable th) {
        }
        Executors.newSingleThreadExecutor().execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.27
            @Override // java.lang.Runnable
            public void run() {
                File tmpFile = null;
                boolean success = true;
                try {
                    File file2 = new File(MainActivity.this.getCacheDir(), "soundpacks");
                    if (!file2.exists()) {
                        file2.mkdirs();
                    }
                    tmpFile = new File(file2, String.valueOf(str) + ".sndpack");
                    ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(tmpFile)));
                    JSONArray jSONArray = new JSONArray();
                    for (int i = 0; i < list.size(); i++) {
                        SoundTile soundTile = (SoundTile) list.get(i);
                        JSONObject jSONObject = new JSONObject();
                        jSONObject.put("id", soundTile.id);
                        jSONObject.put("name", soundTile.name);
                        byte[] audioBytesForTile = MainActivity.this.getAudioBytesForTile(soundTile);
                        if (audioBytesForTile != null && audioBytesForTile.length > 0) {
                            String str2 = "audio_" + i + ".dat";
                            zipOutputStream.putNextEntry(new ZipEntry(str2));
                            zipOutputStream.write(audioBytesForTile);
                            zipOutputStream.closeEntry();
                            jSONObject.put("audio_entry", str2);
                            jSONObject.put("audio_size", audioBytesForTile.length);
                        }
                        if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty()) {
                            File file3 = new File(soundTile.imagePath);
                            if (file3.exists()) {
                                FileInputStream fileInputStream = new FileInputStream(file3);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                byte[] bArr = new byte[4096];
                                while (true) {
                                    int i2 = fileInputStream.read(bArr);
                                    if (i2 == -1) {
                                        break;
                                    } else {
                                        byteArrayOutputStream.write(bArr, 0, i2);
                                    }
                                }
                                fileInputStream.close();
                                byte[] byteArray = byteArrayOutputStream.toByteArray();
                                String str3 = "image_" + i + ".png";
                                zipOutputStream.putNextEntry(new ZipEntry(str3));
                                zipOutputStream.write(byteArray);
                                zipOutputStream.closeEntry();
                                jSONObject.put("image_entry", str3);
                            }
                        }
                        jSONArray.put(jSONObject);
                    }
                    JSONObject jSONObject2 = new JSONObject();
                    jSONObject2.put("format", "sndpack");
                    jSONObject2.put("version", 1);
                    jSONObject2.put("pack_name", str);
                    jSONObject2.put("created_at", System.currentTimeMillis());
                    jSONObject2.put("sound_count", list.size());
                    jSONObject2.put("sounds", jSONArray);
                    zipOutputStream.putNextEntry(new ZipEntry("manifest.json"));
                    zipOutputStream.write(jSONObject2.toString(2).getBytes("UTF-8"));
                    zipOutputStream.closeEntry();
                    zipOutputStream.finish();
                    zipOutputStream.close();
                    try {
                        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        if (externalStoragePublicDirectory == null || !externalStoragePublicDirectory.exists()) {
                            externalStoragePublicDirectory = new File("/storage/emulated/0/Download");
                        }
                        if (externalStoragePublicDirectory.exists()) {
                            File file4 = new File(externalStoragePublicDirectory, String.valueOf(str) + ".sndpack");
                            FileInputStream fileInputStream2 = new FileInputStream(tmpFile);
                            FileOutputStream fileOutputStream = new FileOutputStream(file4);
                            byte[] bArr2 = new byte[8192];
                            while (true) {
                                int i3 = fileInputStream2.read(bArr2);
                                if (i3 == -1) {
                                    break;
                                } else {
                                    fileOutputStream.write(bArr2, 0, i3);
                                }
                            }
                            fileInputStream2.close();
                            fileOutputStream.close();
                        }
                    } catch (Throwable th2) {
                    }
                } catch (Throwable th3) {
                    th3.printStackTrace();
                    success = false;
                }
                final File file = tmpFile;
                final boolean z = success;
                MainActivity mainActivity = MainActivity.this;
                final AlertDialog alertDialog = alertDialogCreate;
                final List list2 = list;
                mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.27.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (alertDialog.isShowing()) {
                                alertDialog.dismiss();
                            }
                        } catch (Throwable th5) {
                        }
                        if (z && file != null) {
                            MainActivity.this.exitSelectionMode();
                            MainActivity.this.launchSystemShareChooser(file, list2.size());
                        }
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchSystemShareChooser(File file, int i) {
        try {
            Uri uriForFile = SoundpackFileProvider.getUriForFile(file);
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("application/octet-stream");
            intent.putExtra("android.intent.extra.STREAM", uriForFile);
            intent.putExtra("android.intent.extra.SUBJECT", file.getName());
            intent.putExtra("android.intent.extra.TEXT", "Here is a sound pack (" + i + " sound" + (i == 1 ? "" : "s") + "): " + file.getName());
            intent.setClipData(ClipData.newRawUri("soundpack", uriForFile));
            intent.addFlags(1);
            Intent intentCreateChooser = Intent.createChooser(intent, "Share Sound Pack via");
            intentCreateChooser.addFlags(1);
            startActivity(intentCreateChooser);
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openSndpackPicker() {
        File[] fileArrListFiles;
        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (externalStoragePublicDirectory == null || !externalStoragePublicDirectory.exists()) {
            externalStoragePublicDirectory = new File("/storage/emulated/0/Download");
        }
        final ArrayList<File> arrayList = new ArrayList();
        if (externalStoragePublicDirectory.exists() && (fileArrListFiles = externalStoragePublicDirectory.listFiles()) != null) {
            for (File file : fileArrListFiles) {
                if (file.isFile() && file.getName().toLowerCase().endsWith(".sndpack")) {
                    arrayList.add(file);
                }
            }
        }
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add("📂 Browse Device Storage...");
        for (File file2 : arrayList) {
            arrayList2.add("📦 " + file2.getName() + " (" + (file2.length() / 1024) + " KB)");
        }
        new AlertDialog.Builder(this).setTitle("Select .sndpack to Import").setItems((String[]) arrayList2.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.28
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    try {
                        Intent intent = new Intent("android.intent.action.GET_CONTENT");
                        intent.setType("*/*");
                        intent.addCategory("android.intent.category.OPENABLE");
                        MainActivity.this.startActivityForResult(Intent.createChooser(intent, "Select Sound Pack (.sndpack)"), MainActivity.REQ_PICK_SNDPACK);
                        return;
                    } catch (Throwable th) {
                        return;
                    }
                }
                MainActivity.this.importSndpackFromFile((File) arrayList.get(i - 1));
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importSndpackFromFile(File file) {
        try {
            importSndpackStream(new FileInputStream(file), file.getName());
        } catch (Throwable th) {
        }
    }

    private void importSndpackStream(final InputStream inputStream, final String str) {
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("Importing Sound Pack...").setMessage("Extracting sounds and images from " + str + "...").setCancelable(false).create();
        alertDialogCreate.show();
        Executors.newSingleThreadExecutor().execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.29
            @Override // java.lang.Runnable
            public void run() {
                String packName = str;
                int importedCount = 0;
                String errMessage = null;
                int i2 = 0;
                String string = str;
                final ArrayList arrayList = new ArrayList();
                try {
                    HashMap<String, byte[]> map = new HashMap<>();
                    ZipInputStream zipInputStream = new ZipInputStream(new BufferedInputStream(inputStream));
                    byte[] bArr = new byte[8192];
                    while (true) {
                        ZipEntry nextEntry = zipInputStream.getNextEntry();
                        if (nextEntry == null) {
                            break;
                        }
                        if (!nextEntry.isDirectory()) {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            while (true) {
                                int i3 = zipInputStream.read(bArr);
                                if (i3 == -1) {
                                    break;
                                } else {
                                    byteArrayOutputStream.write(bArr, 0, i3);
                                }
                            }
                            String name = nextEntry.getName();
                            int iLastIndexOf = name.lastIndexOf(47);
                            if (iLastIndexOf >= 0) {
                                name = name.substring(iLastIndexOf + 1);
                            }
                            map.put(name, byteArrayOutputStream.toByteArray());
                        }
                        zipInputStream.closeEntry();
                    }
                    zipInputStream.close();
                    File file = new File(MainActivity.this.getFilesDir(), "sounds");
                    file.mkdirs();
                    File file2 = new File(MainActivity.this.getFilesDir(), "images");
                    file2.mkdirs();
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (map.containsKey("manifest.json")) {
                        JSONObject jSONObject = new JSONObject(new String((byte[]) map.get("manifest.json"), "UTF-8"));
                        if (jSONObject.has("pack_name")) {
                            string = jSONObject.getString("pack_name");
                        }
                        JSONArray jSONArray = jSONObject.getJSONArray("sounds");
                        for (int i4 = 0; i4 < jSONArray.length(); i4++) {
                            JSONObject jSONObject2 = jSONArray.getJSONObject(i4);
                            String strOptString = jSONObject2.optString("name", "Sound " + (i4 + 1));
                            String strOptString2 = jSONObject2.optString("audio_entry", "");
                            String strOptString3 = jSONObject2.optString("image_entry", "");
                            String str3 = "t_" + (((long) i4) + jCurrentTimeMillis);
                            String absolutePath = "";
                            String absolutePath2 = "";
                            int iLastIndexOf2 = strOptString2.lastIndexOf(47);
                            if (iLastIndexOf2 >= 0) {
                                strOptString2 = strOptString2.substring(iLastIndexOf2 + 1);
                            }
                            if (!strOptString2.isEmpty() && map.containsKey(strOptString2)) {
                                File file3 = new File(file, "sound_" + str3 + ".dat");
                                FileOutputStream fileOutputStream = new FileOutputStream(file3);
                                fileOutputStream.write((byte[]) map.get(strOptString2));
                                fileOutputStream.close();
                                absolutePath = file3.getAbsolutePath();
                            }
                            int iLastIndexOf3 = strOptString3.lastIndexOf(47);
                            String strSubstring = iLastIndexOf3 >= 0 ? strOptString3.substring(iLastIndexOf3 + 1) : strOptString3;
                            if (!strSubstring.isEmpty() && map.containsKey(strSubstring)) {
                                File file4 = new File(file2, "img_" + str3 + ".png");
                                FileOutputStream fileOutputStream2 = new FileOutputStream(file4);
                                fileOutputStream2.write((byte[]) map.get(strSubstring));
                                fileOutputStream2.close();
                                absolutePath2 = file4.getAbsolutePath();
                            }
                            arrayList.add(new SoundTile(str3, strOptString, "file", "", absolutePath, absolutePath2));
                            i2++;
                        }
                        packName = string;
                        errMessage = null;
                        importedCount = i2;
                    } else {
                        int i5 = 0;
                        for (Map.Entry<String, byte[]> entry : map.entrySet()) {
                            String lowerCase = ((String) entry.getKey()).toLowerCase();
                            if (lowerCase.endsWith(".dat") || lowerCase.endsWith(".wav") || lowerCase.endsWith(".mp3") || lowerCase.endsWith(".ogg") || lowerCase.endsWith(".m4a")) {
                                String str4 = "t_" + (((long) i5) + jCurrentTimeMillis);
                                File file5 = new File(file, "sound_" + str4 + ".dat");
                                FileOutputStream fileOutputStream3 = new FileOutputStream(file5);
                                fileOutputStream3.write((byte[]) entry.getValue());
                                fileOutputStream3.close();
                                String str5 = (String) entry.getKey();
                                int iLastIndexOf4 = str5.lastIndexOf(47);
                                String strSubstring2 = iLastIndexOf4 >= 0 ? str5.substring(iLastIndexOf4 + 1) : str5;
                                int iLastIndexOf5 = strSubstring2.lastIndexOf(46);
                                if (iLastIndexOf5 > 0) {
                                    strSubstring2 = strSubstring2.substring(0, iLastIndexOf5);
                                }
                                arrayList.add(new SoundTile(str4, strSubstring2, "file", "", file5.getAbsolutePath(), ""));
                                i2++;
                                i5++;
                            }
                        }
                        packName = string;
                        errMessage = null;
                        importedCount = i2;
                    }
                } catch (Throwable th) {
                    packName = string;
                    importedCount = 0;
                    th.printStackTrace();
                    errMessage = th.getMessage();
                }
                final String str2 = packName;
                final int i = importedCount;
                final String message = errMessage;
                MainActivity mainActivity = MainActivity.this;
                final AlertDialog alertDialog = alertDialogCreate;
                mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.29.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (alertDialog.isShowing()) {
                                alertDialog.dismiss();
                            }
                        } catch (Throwable th2) {
                        }
                        if (i > 0) {
                            MainActivity.this.tiles.addAll(arrayList);
                            MainActivity.this.saveTiles();
                            MainActivity.this.renderGrid();
                            new AlertDialog.Builder(MainActivity.this).setTitle("🎉 Sounds Imported!").setMessage("Successfully imported " + i + " sound(s) from '" + str2 + "' into your soundboard!").setPositiveButton("Awesome", (DialogInterface.OnClickListener) null).show();
                            return;
                        }
                        if (message != null) {
                        }
                    }
                });
            }
        });
    }

    private InputStream openStreamFromUri(Uri uri) throws Exception {
        String path;
        if (uri == null) {
            return null;
        }
        if ("file".equalsIgnoreCase(uri.getScheme()) && (path = uri.getPath()) != null) {
            File file = new File(path);
            if (file.exists()) {
                return new FileInputStream(file);
            }
        }
        return getContentResolver().openInputStream(uri);
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent != null) {
            String action = intent.getAction();
            Uri data = null;
            if ("android.intent.action.VIEW".equals(action) || "android.intent.action.EDIT".equals(action)) {
                data = intent.getData();
            } else if ("android.intent.action.SEND".equals(action)) {
                data = (Uri) intent.getParcelableExtra("android.intent.extra.STREAM");
            }
            if (data != null) {
                try {
                    InputStream inputStreamOpenStreamFromUri = openStreamFromUri(data);
                    if (inputStreamOpenStreamFromUri != null) {
                        String lastPathSegment = data.getLastPathSegment();
                        if (lastPathSegment == null) {
                            lastPathSegment = "Shared Sound Pack";
                        }
                        importSndpackStream(inputStreamOpenStreamFromUri, lastPathSegment);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    private void stopAllAudioQuiet() {
        synchronized (this.playerLock) {
            if (this.currentPlayer != null) {
                try {
                    if (this.currentPlayer.isPlaying()) {
                        this.currentPlayer.stop();
                    }
                    this.currentPlayer.reset();
                    this.currentPlayer.release();
                } catch (Throwable th) {
                }
                this.currentPlayer = null;
            }
            this.currentPlayingTileId = null;
        }
        if (this.dialogTestPlayer != null) {
            try {
                if (this.dialogTestPlayer.isPlaying()) {
                    this.dialogTestPlayer.stop();
                }
                this.dialogTestPlayer.reset();
                this.dialogTestPlayer.release();
            } catch (Throwable th2) {
            }
            this.dialogTestPlayer = null;
        }
        if (this.trimPlayerInstance != null) {
            try {
                if (this.trimPlayerInstance.isPlaying()) {
                    this.trimPlayerInstance.stop();
                }
                this.trimPlayerInstance.reset();
                this.trimPlayerInstance.release();
            } catch (Throwable th3) {
            }
            this.trimPlayerInstance = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopAllAudio() {
        stopAllAudioQuiet();
    }

    private int getGridColumns() {
        int i = getSharedPreferences("soundboard_prefs", 0).getInt("grid_columns", 2);
        int i2 = i >= 2 ? i : 2;
        if (i2 > 5) {
            return 5;
        }
        return i2;
    }

    private void setGridColumns(int i) {
        int i2 = i >= 2 ? i : 2;
        int i3 = i2 <= 5 ? i2 : 5;
        this.gridColumns = i3;
        getSharedPreferences("soundboard_prefs", 0).edit().putInt("grid_columns", i3).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openSettingsPage() {
        startActivity(new Intent(this, (Class<?>) SettingsActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadTiles() {
        this.tiles.clear();
        String string = getSharedPreferences("soundboard_prefs", 0).getString("tiles_json", "");
        if (string != null && !string.trim().isEmpty()) {
            try {
                JSONArray jSONArray = new JSONArray(string);
                for (int i = 0; i < jSONArray.length(); i++) {
                    SoundTile tileFromJson = parseTileFromJson(jSONArray.getJSONObject(i));
                    if (tileFromJson != null) {
                        this.tiles.add(tileFromJson);
                    }
                }
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
        if (this.tiles.size() == 4 && "t1".equals(this.tiles.get(0).id) && "t2".equals(this.tiles.get(1).id) && "t3".equals(this.tiles.get(2).id) && "t4".equals(this.tiles.get(3).id)) {
            this.tiles.clear();
            saveTiles();
        }
    }

    private static SoundTile parseTileFromJson(JSONObject jSONObject) {
        JSONArray jSONArrayOptJSONArray;
        SoundTile tileFromJson;
        if (jSONObject == null) {
            return null;
        }
        SoundTile soundTile = new SoundTile();
        soundTile.id = jSONObject.optString("id", "t_" + System.currentTimeMillis());
        soundTile.name = jSONObject.optString("name", "Sound");
        soundTile.audioType = jSONObject.optString("audioType", "raw");
        soundTile.rawResName = jSONObject.optString("rawResName", "sound_coin");
        soundTile.audioPath = jSONObject.optString("audioPath", "");
        soundTile.imagePath = jSONObject.optString("imagePath", "");
        soundTile.isGroup = jSONObject.optBoolean("isGroup", false) || "group".equals(soundTile.audioType);
        soundTile.groupTiles = new ArrayList();
        if (soundTile.isGroup && (jSONArrayOptJSONArray = jSONObject.optJSONArray("groupTiles")) != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                if (jSONObjectOptJSONObject != null && (tileFromJson = parseTileFromJson(jSONObjectOptJSONObject)) != null) {
                    soundTile.groupTiles.add(tileFromJson);
                }
            }
        }
        return soundTile;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveTiles() {
        try {
            JSONArray jSONArray = new JSONArray();
            Iterator<SoundTile> it = this.tiles.iterator();
            while (it.hasNext()) {
                JSONObject jSONObjectSerializeTileToJson = serializeTileToJson(it.next());
                if (jSONObjectSerializeTileToJson != null) {
                    jSONArray.put(jSONObjectSerializeTileToJson);
                }
            }
            getSharedPreferences("soundboard_prefs", 0).edit().putString("tiles_json", jSONArray.toString()).apply();
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    private static JSONObject serializeTileToJson(SoundTile soundTile) {
        if (soundTile == null) {
            return null;
        }
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("id", soundTile.id);
            jSONObject.put("name", soundTile.name);
            jSONObject.put("audioType", soundTile.audioType);
            jSONObject.put("rawResName", soundTile.rawResName);
            jSONObject.put("audioPath", soundTile.audioPath);
            jSONObject.put("imagePath", soundTile.imagePath);
            jSONObject.put("isGroup", soundTile.isGroup);
            if (soundTile.isGroup && soundTile.groupTiles != null) {
                JSONArray jSONArray = new JSONArray();
                Iterator<SoundTile> it = soundTile.groupTiles.iterator();
                while (it.hasNext()) {
                    JSONObject jSONObjectSerializeTileToJson = serializeTileToJson(it.next());
                    if (jSONObjectSerializeTileToJson != null) {
                        jSONArray.put(jSONObjectSerializeTileToJson);
                    }
                }
                jSONObject.put("groupTiles", jSONArray);
            }
            return jSONObject;
        } catch (Throwable th) {
            return null;
        }
    }

    private SoundTile findTileById(String str) {
        if (str == null) {
            return null;
        }
        for (SoundTile soundTile : this.tiles) {
            if (!str.equals(soundTile.id)) {
                if (soundTile.isGroup && soundTile.groupTiles != null) {
                    for (SoundTile soundTile2 : soundTile.groupTiles) {
                        if (str.equals(soundTile2.id)) {
                            return soundTile2;
                        }
                    }
                }
            } else {
                return soundTile;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void renderGrid() {
        int i;
        this.gridContainer.removeAllViews();
        if (this.btnFloatingStop != null) {
            this.btnFloatingStop.setVisibility(this.tiles.isEmpty() ? 8 : 0);
        }
        int size = this.tiles.size();
        if (size == 0) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            int iApplyDimension = (int) TypedValue.applyDimension(1, 48.0f, getResources().getDisplayMetrics());
            linearLayout.setPadding(iApplyDimension, iApplyDimension, iApplyDimension, iApplyDimension);
            TextView textView = new TextView(this);
            textView.setText("🎵");
            textView.setTextSize(44.0f);
            textView.setGravity(17);
            linearLayout.addView(textView);
            TextView textView2 = new TextView(this);
            textView2.setText("No Sounds Yet");
            textView2.setTextSize(18.0f);
            textView2.setTextColor(-1);
            textView2.setTypeface(null, 1);
            textView2.setGravity(17);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.topMargin = (int) TypedValue.applyDimension(1, 12.0f, getResources().getDisplayMetrics());
            textView2.setLayoutParams(layoutParams);
            linearLayout.addView(textView2);
            TextView textView3 = new TextView(this);
            textView3.setText("Open Menu (top right) to add a sound tile or import soundpacks.");
            textView3.setTextSize(14.0f);
            textView3.setTextColor(Color.parseColor("#FFCAC4D0"));
            textView3.setGravity(17);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams2.topMargin = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
            textView3.setLayoutParams(layoutParams2);
            linearLayout.addView(textView3);
            this.gridContainer.addView(linearLayout);
            return;
        }
        int i2 = this.gridColumns;
        if (i2 < 2) {
            i2 = 2;
        }
        int i3 = i2 > 5 ? 5 : i2;
        int iApplyDimension2 = i3 <= 3 ? (int) TypedValue.applyDimension(1, 10.0f, getResources().getDisplayMetrics()) : (int) TypedValue.applyDimension(1, 6.0f, getResources().getDisplayMetrics());
        if (i3 == 2) {
            i = 8;
        } else if (i3 == 3) {
            i = 6;
        } else {
            i = i3 == 4 ? 4 : 3;
        }
        int iApplyDimension3 = (int) TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
        for (int i4 = 0; i4 < size; i4 += i3) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams3.bottomMargin = iApplyDimension2;
            linearLayout2.setLayoutParams(layoutParams3);
            int i5 = 0;
            while (i5 < i3) {
                int i6 = i4 + i5;
                if (i6 < size) {
                    View viewCreateTileView = createTileView(this.tiles.get(i6));
                    LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                    layoutParams4.leftMargin = i5 == 0 ? 0 : iApplyDimension3;
                    layoutParams4.rightMargin = i5 == i3 + (-1) ? 0 : iApplyDimension3;
                    viewCreateTileView.setLayoutParams(layoutParams4);
                    linearLayout2.addView(viewCreateTileView);
                } else {
                    View view = new View(this);
                    LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                    layoutParams5.leftMargin = i5 == 0 ? 0 : iApplyDimension3;
                    layoutParams5.rightMargin = i5 == i3 + (-1) ? 0 : iApplyDimension3;
                    view.setLayoutParams(layoutParams5);
                    view.setOnDragListener(new View.OnDragListener() { // from class: com.nopeprosonly.opensound.MainActivity.30
                        @Override // android.view.View.OnDragListener
                        public boolean onDrag(View view2, DragEvent dragEvent) {
                            switch (dragEvent.getAction()) {
                                case 1:
                                    return true;
                                case 2:
                                default:
                                    return false;
                                case PDF417Common.MIN_ROWS_IN_BARCODE /* 3 */:
                                    view2.setBackground(null);
                                    String str = (String) dragEvent.getLocalState();
                                    if (str != null) {
                                        MainActivity.this.reorderTileToEnd(str);
                                    }
                                    return true;
                                case 4:
                                    view2.setBackground(null);
                                    return true;
                                case 5:
                                    view2.setBackgroundResource(R.drawable.focus_ring);
                                    return true;
                                case 6:
                                    view2.setBackground(null);
                                    return true;
                            }
                        }
                    });
                    linearLayout2.addView(view);
                }
                i5++;
            }
            this.gridContainer.addView(linearLayout2);
        }
    }

    private View createTileView(final SoundTile soundTile) {
        int iApplyDimension;
        int iApplyDimension2;
        int iApplyDimension3;
        int i;
        int iApplyDimension4;
        int i2;
        int iApplyDimension5;
        Bitmap bitmapDecodeFile;
        int i3;
        int i4;
        Bitmap bitmapDecodeFile2;
        boolean z = this.isSelectionMode && this.selectedTileIds.contains(soundTile.id);
        final FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundResource(z ? R.drawable.card_tile_selected : R.drawable.tile_selector);
        frameLayout.setClipToOutline(true);
        frameLayout.setClickable(true);
        frameLayout.setFocusable(true);
        if (this.gridColumns == 2) {
            iApplyDimension = (int) TypedValue.applyDimension(1, 12.0f, getResources().getDisplayMetrics());
            iApplyDimension2 = (int) TypedValue.applyDimension(1, 14.0f, getResources().getDisplayMetrics());
            iApplyDimension3 = (int) TypedValue.applyDimension(1, 88.0f, getResources().getDisplayMetrics());
            i = 14;
            iApplyDimension4 = (int) TypedValue.applyDimension(1, 46.0f, getResources().getDisplayMetrics());
            i2 = 34;
            iApplyDimension5 = (int) TypedValue.applyDimension(1, 160.0f, getResources().getDisplayMetrics());
        } else if (this.gridColumns == 3) {
            iApplyDimension = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
            iApplyDimension2 = (int) TypedValue.applyDimension(1, 12.0f, getResources().getDisplayMetrics());
            iApplyDimension3 = (int) TypedValue.applyDimension(1, 60.0f, getResources().getDisplayMetrics());
            i = 12;
            iApplyDimension4 = (int) TypedValue.applyDimension(1, 38.0f, getResources().getDisplayMetrics());
            i2 = 26;
            iApplyDimension5 = (int) TypedValue.applyDimension(1, 128.0f, getResources().getDisplayMetrics());
        } else if (this.gridColumns == 4) {
            iApplyDimension = (int) TypedValue.applyDimension(1, 6.0f, getResources().getDisplayMetrics());
            iApplyDimension2 = (int) TypedValue.applyDimension(1, 10.0f, getResources().getDisplayMetrics());
            iApplyDimension3 = (int) TypedValue.applyDimension(1, 42.0f, getResources().getDisplayMetrics());
            i = 10;
            iApplyDimension4 = (int) TypedValue.applyDimension(1, 30.0f, getResources().getDisplayMetrics());
            i2 = 20;
            iApplyDimension5 = (int) TypedValue.applyDimension(1, 98.0f, getResources().getDisplayMetrics());
        } else {
            iApplyDimension = (int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics());
            iApplyDimension2 = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
            iApplyDimension3 = (int) TypedValue.applyDimension(1, 32.0f, getResources().getDisplayMetrics());
            i = 9;
            iApplyDimension4 = (int) TypedValue.applyDimension(1, 25.0f, getResources().getDisplayMetrics());
            i2 = 16;
            iApplyDimension5 = (int) TypedValue.applyDimension(1, 78.0f, getResources().getDisplayMetrics());
        }
        frameLayout.setMinimumHeight(iApplyDimension5);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(iApplyDimension, iApplyDimension, iApplyDimension, iApplyDimension2);
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -2, 49));
        TextView textView = new TextView(this);
        textView.setText(soundTile.name);
        textView.setTextColor(-1);
        textView.setTextSize(i);
        textView.setTypeface(null, 1);
        textView.setGravity(49);
        textView.setTextAlignment(4);
        textView.setSingleLine(false);
        textView.setMaxLines(2);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        if (this.isSelectionMode) {
            textView.setPadding(0, 0, iApplyDimension4, 0);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = (int) TypedValue.applyDimension(1, this.gridColumns <= 3 ? 6 : 3, getResources().getDisplayMetrics());
        textView.setLayoutParams(layoutParams);
        FrameLayout frameLayout2 = new FrameLayout(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(iApplyDimension3, iApplyDimension3);
        layoutParams2.gravity = 1;
        frameLayout2.setLayoutParams(layoutParams2);
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        TextView textView2 = new TextView(this);
        textView2.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        textView2.setGravity(17);
        textView2.setTextSize(i2);
        if (soundTile.isGroup) {
            textView2.setText("📁");
            textView2.setTextColor(Color.parseColor("#FFD0BCFF"));
            if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty() && new File(soundTile.imagePath).exists() && (bitmapDecodeFile2 = BitmapFactory.decodeFile(soundTile.imagePath)) != null) {
                imageView.setImageBitmap(bitmapDecodeFile2);
                textView2.setVisibility(8);
                imageView.setVisibility(0);
            } else {
                textView2.setVisibility(0);
                imageView.setVisibility(8);
            }
        } else {
            textView2.setText("🎵");
            if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty() && new File(soundTile.imagePath).exists() && (bitmapDecodeFile = BitmapFactory.decodeFile(soundTile.imagePath)) != null) {
                imageView.setImageBitmap(bitmapDecodeFile);
                textView2.setVisibility(8);
                imageView.setVisibility(0);
            } else {
                textView2.setVisibility(0);
                imageView.setVisibility(8);
            }
        }
        frameLayout2.addView(textView2);
        frameLayout2.addView(imageView);
        TextView textView3 = new TextView(this);
        if (this.isSelectionMode) {
            textView3.setText(z ? "✓" : "Tap");
            textView3.setTextColor(z ? -5011201 : -7435622);
            textView3.setVisibility(0);
        } else if (soundTile.isGroup) {
            int size = soundTile.groupTiles != null ? soundTile.groupTiles.size() : 0;
            textView3.setText(String.valueOf(size) + " sound" + (size == 1 ? "" : "s"));
            textView3.setTextColor(-3097345);
            textView3.setVisibility(0);
        } else {
            if (this.gridColumns <= 3) {
                textView3.setText("hold & drag");
                textView3.setVisibility(0);
            } else {
                textView3.setVisibility(8);
            }
            textView3.setTextColor(-3488560);
        }
        textView3.setTextSize(this.gridColumns == 2 ? 10 : 8);
        textView3.setGravity(17);
        linearLayout.addView(textView);
        linearLayout.addView(frameLayout2);
        linearLayout.addView(textView3);
        frameLayout.addView(linearLayout);
        final View view = new View(this);
        view.setLayoutParams(new FrameLayout.LayoutParams((int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics()), -1, 8388611));
        view.setBackgroundColor(Color.parseColor("#FFB388FF"));
        view.setVisibility(8);
        frameLayout.addView(view);
        final View view2 = new View(this);
        view2.setLayoutParams(new FrameLayout.LayoutParams((int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics()), -1, 8388613));
        view2.setBackgroundColor(Color.parseColor("#FFB388FF"));
        view2.setVisibility(8);
        frameLayout.addView(view2);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setLayoutParams(new FrameLayout.LayoutParams(-2, -2, 17));
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(17);
        linearLayout2.setBackgroundResource(R.drawable.chip_preset_bg);
        int iApplyDimension6 = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
        int iApplyDimension7 = (int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics());
        linearLayout2.setPadding(iApplyDimension6, iApplyDimension7, iApplyDimension6, iApplyDimension7);
        TextView textView4 = new TextView(this);
        textView4.setText(soundTile.isGroup ? "📁 + Add" : "📁 Group");
        textView4.setTextColor(-1);
        textView4.setTextSize(11.0f);
        textView4.setTypeface(null, 1);
        linearLayout2.addView(textView4);
        linearLayout2.setVisibility(8);
        frameLayout.addView(linearLayout2);
        int iApplyDimension8 = this.gridColumns <= 3 ? (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics()) : (int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics());
        if (this.isSelectionMode) {
            TextView textView5 = new TextView(this);
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(iApplyDimension4, iApplyDimension4, 8388661);
            layoutParams3.setMargins(0, iApplyDimension8, iApplyDimension8, 0);
            textView5.setLayoutParams(layoutParams3);
            textView5.setGravity(17);
            if (this.gridColumns == 2) {
                i4 = 13;
            } else {
                i4 = this.gridColumns == 3 ? 11 : 9;
            }
            textView5.setTextSize(i4);
            textView5.setTypeface(null, 1);
            if (z) {
                textView5.setBackgroundResource(R.drawable.chip_frame_done);
                textView5.setText("✓");
                textView5.setTextColor(-1);
            } else {
                textView5.setBackgroundResource(R.drawable.chip_frame_pending);
                textView5.setText("");
            }
            frameLayout.addView(textView5);
        } else {
            TextView textView6 = new TextView(this);
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(iApplyDimension4, iApplyDimension4, 8388691);
            layoutParams4.setMargins(0, 0, 0, 0);
            textView6.setLayoutParams(layoutParams4);
            textView6.setGravity(17);
            textView6.setText("⚙");
            textView6.setTextColor(Color.parseColor("#FFD0BCFF"));
            if (this.gridColumns == 2) {
                i3 = 18;
            } else if (this.gridColumns == 3) {
                i3 = 15;
            } else {
                i3 = this.gridColumns == 4 ? 13 : 11;
            }
            textView6.setTextSize(i3);
            textView6.setBackgroundResource(R.drawable.tile_gear_selector);
            textView6.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.31
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    if (soundTile.isGroup) {
                        MainActivity.this.showGroupEditDialog(soundTile);
                    } else {
                        MainActivity.this.showEditDialog(soundTile);
                    }
                }
            });
            textView6.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.32
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view3) {
                    if (soundTile.isGroup) {
                        MainActivity.this.showGroupEditDialog(soundTile);
                        return true;
                    }
                    MainActivity.this.showEditDialog(soundTile);
                    return true;
                }
            });
            textView6.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.33
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view3, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        view3.setAlpha(0.6f);
                        return false;
                    }
                    if (action == 1 || action == 3) {
                        view3.setAlpha(1.0f);
                        return false;
                    }
                    return false;
                }
            });
            frameLayout.addView(textView6);
        }
        final Handler handler = new Handler(Looper.getMainLooper());
        final boolean[] zArr = new boolean[1];
        final boolean[] zArr2 = new boolean[1];
        final float[] fArr = {0.0f, 0.0f};
        final int scaledTouchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        final int i5 = (int) (scaledTouchSlop * 1.5f);
        final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.34
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = true;
                if (frameLayout.getParent() != null) {
                    frameLayout.getParent().requestDisallowInterceptTouchEvent(true);
                }
                try {
                    Vibrator vibrator = (Vibrator) MainActivity.this.getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(35L);
                    }
                } catch (Throwable th) {
                }
                frameLayout.animate().scaleX(1.06f).scaleY(1.06f).setDuration(100L).start();
            }
        };
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.35
            @Override // android.view.View.OnClickListener
            public void onClick(View view3) {
                if (MainActivity.this.isSelectionMode) {
                    MainActivity.this.toggleTileSelection(soundTile.id);
                } else if (soundTile.isGroup) {
                    MainActivity.this.showGroupPopup(soundTile);
                } else {
                    MainActivity.this.playSound(soundTile);
                }
            }
        });
        frameLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.36
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view3) {
                if (!zArr[0]) {
                    runnable.run();
                    return true;
                }
                return true;
            }
        });
        frameLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.37
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view3, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    zArr[0] = false;
                    zArr2[0] = false;
                    fArr[0] = motionEvent.getRawX();
                    fArr[1] = motionEvent.getRawY();
                    handler.removeCallbacks(runnable);
                    handler.postDelayed(runnable, 350L);
                    return false;
                }
                if (actionMasked == 2) {
                    float fAbs = Math.abs(motionEvent.getRawX() - fArr[0]);
                    float fAbs2 = Math.abs(motionEvent.getRawY() - fArr[1]);
                    if (!zArr[0]) {
                        if (fAbs <= scaledTouchSlop && fAbs2 <= scaledTouchSlop) {
                            return false;
                        }
                        handler.removeCallbacks(runnable);
                        return false;
                    }
                    if (zArr2[0]) {
                        return false;
                    }
                    if (fAbs <= i5 && fAbs2 <= i5) {
                        return false;
                    }
                    zArr2[0] = true;
                    handler.removeCallbacks(runnable);
                    frameLayout.animate().scaleX(1.0f).scaleY(1.0f).setDuration(50L).start();
                    ClipData clipData = new ClipData(soundTile.id, new String[]{"text/plain"}, new ClipData.Item(soundTile.id));
                    View.DragShadowBuilder dragShadowBuilder = new View.DragShadowBuilder(frameLayout);
                    if (Build.VERSION.SDK_INT >= 24) {
                        frameLayout.startDragAndDrop(clipData, dragShadowBuilder, soundTile.id, 0);
                    } else {
                        frameLayout.startDrag(clipData, dragShadowBuilder, soundTile.id, 0);
                    }
                    frameLayout.setAlpha(0.35f);
                    return true;
                }
                if (actionMasked == 1) {
                    handler.removeCallbacks(runnable);
                    frameLayout.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80L).start();
                    if (!zArr[0]) {
                        return false;
                    }
                    zArr[0] = false;
                    if (zArr2[0]) {
                        return false;
                    }
                    if (MainActivity.this.isSelectionMode) {
                        MainActivity.this.toggleTileSelection(soundTile.id);
                    } else if (!soundTile.isGroup) {
                        MainActivity.this.enterSelectionMode(soundTile.id);
                    } else {
                        MainActivity.this.showGroupContextMenu(soundTile);
                    }
                    return true;
                }
                if (actionMasked != 3) {
                    return false;
                }
                handler.removeCallbacks(runnable);
                frameLayout.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80L).start();
                zArr[0] = false;
                zArr2[0] = false;
                return false;
            }
        });
        final boolean z2 = z;
        frameLayout.setOnDragListener(new View.OnDragListener() { // from class: com.nopeprosonly.opensound.MainActivity.38
            @Override // android.view.View.OnDragListener
            public boolean onDrag(View view3, DragEvent dragEvent) {
                int i6 = R.drawable.card_tile_selected;
                float width = view3.getWidth();
                switch (dragEvent.getAction()) {
                    case 1:
                        return true;
                    case 2:
                    case 5:
                        float x = dragEvent.getX();
                        if (x < 0.28f * width) {
                            view.setVisibility(0);
                            view2.setVisibility(8);
                            linearLayout2.setVisibility(8);
                            view3.setScaleX(1.0f);
                            view3.setScaleY(1.0f);
                            if (!z2) {
                                i6 = R.drawable.tile_selector;
                            }
                            view3.setBackgroundResource(i6);
                        } else if (x > width * 0.72f) {
                            view.setVisibility(8);
                            view2.setVisibility(0);
                            linearLayout2.setVisibility(8);
                            view3.setScaleX(1.0f);
                            view3.setScaleY(1.0f);
                            if (!z2) {
                                i6 = R.drawable.tile_selector;
                            }
                            view3.setBackgroundResource(i6);
                        } else {
                            view.setVisibility(8);
                            view2.setVisibility(8);
                            linearLayout2.setVisibility(0);
                            view3.setScaleX(1.06f);
                            view3.setScaleY(1.06f);
                            view3.setBackgroundResource(R.drawable.card_tile_selected);
                        }
                        return true;
                    case PDF417Common.MIN_ROWS_IN_BARCODE /* 3 */:
                        view.setVisibility(8);
                        view2.setVisibility(8);
                        linearLayout2.setVisibility(8);
                        view3.setScaleX(1.0f);
                        view3.setScaleY(1.0f);
                        if (!z2) {
                            i6 = R.drawable.tile_selector;
                        }
                        view3.setBackgroundResource(i6);
                        String str = (String) dragEvent.getLocalState();
                        if (str != null && !str.equals(soundTile.id)) {
                            float x2 = dragEvent.getX();
                            if (x2 < 0.28f * width) {
                                MainActivity.this.reorderTileBefore(str, soundTile.id);
                            } else if (x2 > width * 0.72f) {
                                MainActivity.this.reorderTileAfter(str, soundTile.id);
                            } else {
                                MainActivity.this.groupTilesTogether(str, soundTile.id);
                            }
                        }
                        return true;
                    case 4:
                    case 6:
                        view.setVisibility(8);
                        view2.setVisibility(8);
                        linearLayout2.setVisibility(8);
                        view3.setScaleX(1.0f);
                        view3.setScaleY(1.0f);
                        frameLayout.setAlpha(1.0f);
                        if (!z2) {
                            i6 = R.drawable.tile_selector;
                        }
                        view3.setBackgroundResource(i6);
                        return true;
                    default:
                        return false;
                }
            }
        });
        return frameLayout;
    }

    private void reorderTile(String str, String str2) {
        reorderTileBefore(str, str2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reorderTileBefore(String str, String str2) {
        if (str != null && str2 != null && !str.equals(str2)) {
            SoundTile soundTileFindTileById = findTileById(str);
            SoundTile soundTileFindTileById2 = findTileById(str2);
            if (soundTileFindTileById != null && soundTileFindTileById2 != null) {
                this.tiles.remove(soundTileFindTileById);
                int iIndexOf = this.tiles.indexOf(soundTileFindTileById2);
                if (iIndexOf >= 0) {
                    this.tiles.add(iIndexOf, soundTileFindTileById);
                } else {
                    this.tiles.add(soundTileFindTileById);
                }
                saveTiles();
                renderGrid();
                try {
                    Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(30L);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reorderTileAfter(String str, String str2) {
        if (str != null && str2 != null && !str.equals(str2)) {
            SoundTile soundTileFindTileById = findTileById(str);
            SoundTile soundTileFindTileById2 = findTileById(str2);
            if (soundTileFindTileById != null && soundTileFindTileById2 != null) {
                this.tiles.remove(soundTileFindTileById);
                int iIndexOf = this.tiles.indexOf(soundTileFindTileById2);
                if (iIndexOf >= 0 && iIndexOf + 1 <= this.tiles.size()) {
                    this.tiles.add(iIndexOf + 1, soundTileFindTileById);
                } else {
                    this.tiles.add(soundTileFindTileById);
                }
                saveTiles();
                renderGrid();
                try {
                    Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(30L);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reorderTileToEnd(String str) {
        SoundTile soundTileFindTileById;
        int iIndexOf;
        if (str != null && (soundTileFindTileById = findTileById(str)) != null && (iIndexOf = this.tiles.indexOf(soundTileFindTileById)) != -1 && iIndexOf != this.tiles.size() - 1) {
            this.tiles.remove(iIndexOf);
            this.tiles.add(soundTileFindTileById);
            saveTiles();
            renderGrid();
            try {
                Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                if (vibrator != null) {
                    vibrator.vibrate(30L);
                }
            } catch (Throwable th) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void groupTilesTogether(String str, String str2) {
        if (str != null && str2 != null && !str.equals(str2)) {
            SoundTile soundTileFindTileById = findTileById(str);
            SoundTile soundTileFindTileById2 = findTileById(str2);
            if (soundTileFindTileById != null && soundTileFindTileById2 != null) {
                if (soundTileFindTileById2.isGroup) {
                    this.tiles.remove(soundTileFindTileById);
                    if (soundTileFindTileById2.groupTiles == null) {
                        soundTileFindTileById2.groupTiles = new ArrayList();
                    }
                    if (soundTileFindTileById.isGroup && soundTileFindTileById.groupTiles != null) {
                        soundTileFindTileById2.groupTiles.addAll(soundTileFindTileById.groupTiles);
                    } else {
                        soundTileFindTileById2.groupTiles.add(soundTileFindTileById);
                    }
                    saveTiles();
                    renderGrid();
                } else if (soundTileFindTileById.isGroup) {
                    this.tiles.remove(soundTileFindTileById2);
                    if (soundTileFindTileById.groupTiles == null) {
                        soundTileFindTileById.groupTiles = new ArrayList();
                    }
                    soundTileFindTileById.groupTiles.add(soundTileFindTileById2);
                    saveTiles();
                    renderGrid();
                } else {
                    int iIndexOf = this.tiles.indexOf(soundTileFindTileById2);
                    this.tiles.remove(soundTileFindTileById);
                    this.tiles.remove(soundTileFindTileById2);
                    SoundTile soundTile = new SoundTile();
                    soundTile.id = "g_" + System.currentTimeMillis();
                    soundTile.name = "Group";
                    soundTile.isGroup = true;
                    soundTile.audioType = "group";
                    soundTile.groupTiles = new ArrayList();
                    soundTile.groupTiles.add(soundTileFindTileById2);
                    soundTile.groupTiles.add(soundTileFindTileById);
                    if (iIndexOf >= 0 && iIndexOf <= this.tiles.size()) {
                        this.tiles.add(iIndexOf, soundTile);
                    } else {
                        this.tiles.add(soundTile);
                    }
                    saveTiles();
                    renderGrid();
                    promptRenameGroup(soundTile);
                }
                try {
                    Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(40L);
                    }
                } catch (Throwable th) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unpackGroup(SoundTile soundTile) {
        int iIndexOf;
        if (soundTile != null && soundTile.isGroup && (iIndexOf = this.tiles.indexOf(soundTile)) >= 0) {
            this.tiles.remove(iIndexOf);
            if (soundTile.groupTiles != null && !soundTile.groupTiles.isEmpty()) {
                this.tiles.addAll(iIndexOf, soundTile.groupTiles);
            }
            saveTiles();
            renderGrid();
            try {
                Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                if (vibrator != null) {
                    vibrator.vibrate(35L);
                }
            } catch (Throwable th) {
            }
        }
    }

    private void promptRenameGroup(final SoundTile soundTile) {
        final EditText editText = new EditText(this);
        editText.setText(soundTile.name);
        editText.setSelectAllOnFocus(true);
        editText.setTextColor(-1);
        int iApplyDimension = (int) TypedValue.applyDimension(1, 16.0f, getResources().getDisplayMetrics());
        FrameLayout frameLayout = new FrameLayout(this);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = iApplyDimension;
        layoutParams.rightMargin = iApplyDimension;
        layoutParams.topMargin = iApplyDimension / 2;
        layoutParams.bottomMargin = iApplyDimension / 2;
        editText.setLayoutParams(layoutParams);
        frameLayout.addView(editText);
        new AlertDialog.Builder(this).setTitle("📁 Name Your Group").setView(frameLayout).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.39
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                String strTrim = editText.getText().toString().trim();
                if (!strTrim.isEmpty()) {
                    soundTile.name = strTrim;
                    MainActivity.this.saveTiles();
                    MainActivity.this.renderGrid();
                }
            }
        }).setNegativeButton("Keep '" + soundTile.name + "'", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGroupPopup(final SoundTile soundTile) {
        Bitmap bitmapDecodeFile;
        if (soundTile != null && soundTile.isGroup) {
            View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_group_popup, (ViewGroup) null);
            TextView textView = (TextView) viewInflate.findViewById(R.id.group_popup_title);
            final TextView textView2 = (TextView) viewInflate.findViewById(R.id.group_popup_subtitle);
            ImageView imageView = (ImageView) viewInflate.findViewById(R.id.group_popup_cover);
            TextView textView3 = (TextView) viewInflate.findViewById(R.id.group_popup_icon_fallback);
            final LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.group_popup_tiles_container);
            textView.setText(soundTile.name);
            int size = soundTile.groupTiles != null ? soundTile.groupTiles.size() : 0;
            textView2.setText(String.valueOf(size) + " sound" + (size == 1 ? "" : "s") + " • Tap sound to play");
            if (soundTile.imagePath != null && !soundTile.imagePath.isEmpty() && new File(soundTile.imagePath).exists() && (bitmapDecodeFile = BitmapFactory.decodeFile(soundTile.imagePath)) != null) {
                imageView.setImageBitmap(bitmapDecodeFile);
                imageView.setVisibility(0);
                textView3.setVisibility(8);
            } else {
                imageView.setVisibility(8);
                textView3.setVisibility(0);
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(viewInflate);
            final AlertDialog alertDialogCreate = builder.create();
            if (alertDialogCreate.getWindow() != null) {
                alertDialogCreate.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.40
                @Override // java.lang.Runnable
                public void run() {
                    linearLayout.removeAllViews();
                    int size2 = soundTile.groupTiles != null ? soundTile.groupTiles.size() : 0;
                    textView2.setText(String.valueOf(size2) + " sound" + (size2 == 1 ? "" : "s") + " • Tap sound to play");
                    if (size2 == 0) {
                        TextView textView4 = new TextView(MainActivity.this);
                        textView4.setText("Group is empty. Tap '+ Add Sound' below.");
                        textView4.setTextColor(Color.parseColor("#FFCAC4D0"));
                        textView4.setTextSize(13.0f);
                        textView4.setGravity(17);
                        textView4.setPadding(0, 40, 0, 40);
                        linearLayout.addView(textView4);
                        return;
                    }
                    int i = ((size2 + 2) - 1) / 2;
                    int iApplyDimension = (int) TypedValue.applyDimension(1, 6.0f, MainActivity.this.getResources().getDisplayMetrics());
                    int i2 = 0;
                    while (i2 < i) {
                        LinearLayout linearLayout2 = new LinearLayout(MainActivity.this);
                        linearLayout2.setOrientation(0);
                        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                        layoutParams.bottomMargin = i2 == i + (-1) ? 0 : iApplyDimension * 2;
                        linearLayout2.setLayoutParams(layoutParams);
                        int i3 = 0;
                        while (i3 < 2) {
                            int i4 = (i2 * 2) + i3;
                            if (i4 >= size2) {
                                View view = new View(MainActivity.this);
                                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                                layoutParams2.leftMargin = i3 == 0 ? 0 : iApplyDimension;
                                layoutParams2.rightMargin = i3 == 1 ? 0 : iApplyDimension;
                                view.setLayoutParams(layoutParams2);
                                linearLayout2.addView(view);
                            } else {
                                View viewCreateGroupChildTileView = MainActivity.this.createGroupChildTileView(soundTile, soundTile.groupTiles.get(i4), this);
                                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                                layoutParams3.leftMargin = i3 == 0 ? 0 : iApplyDimension;
                                layoutParams3.rightMargin = i3 == 1 ? 0 : iApplyDimension;
                                viewCreateGroupChildTileView.setLayoutParams(layoutParams3);
                                linearLayout2.addView(viewCreateGroupChildTileView);
                            }
                            i3++;
                        }
                        linearLayout.addView(linearLayout2);
                        i2++;
                    }
                }
            };
            runnable.run();
            viewInflate.findViewById(R.id.group_popup_btn_close).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.41
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                }
            });
            viewInflate.findViewById(R.id.group_popup_btn_edit).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.42
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                    MainActivity.this.showGroupEditDialog(soundTile);
                }
            });
            viewInflate.findViewById(R.id.group_popup_btn_share).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.43
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (soundTile.groupTiles != null && !soundTile.groupTiles.isEmpty()) {
                        MainActivity.this.executePackCreationAndShare(soundTile.name, soundTile.groupTiles);
                    }
                }
            });
            viewInflate.findViewById(R.id.group_popup_btn_unpack).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.44
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                    MainActivity.this.unpackGroup(soundTile);
                }
            });
            viewInflate.findViewById(R.id.group_popup_btn_add).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.45
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SoundTile soundTile2 = new SoundTile("t_" + System.currentTimeMillis(), "Sound #" + ((soundTile.groupTiles != null ? soundTile.groupTiles.size() : 0) + 1), "raw", "sound_coin", "", "");
                    if (soundTile.groupTiles == null) {
                        soundTile.groupTiles = new ArrayList();
                    }
                    soundTile.groupTiles.add(soundTile2);
                    MainActivity.this.saveTiles();
                    runnable.run();
                    MainActivity.this.showEditDialog(soundTile2);
                }
            });
            alertDialogCreate.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View createGroupChildTileView(final SoundTile soundTile, final SoundTile soundTile2, final Runnable runnable) {
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundResource(R.drawable.tile_selector);
        frameLayout.setClipToOutline(true);
        frameLayout.setClickable(true);
        frameLayout.setFocusable(true);
        int iApplyDimension = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
        int iApplyDimension2 = (int) TypedValue.applyDimension(1, 10.0f, getResources().getDisplayMetrics());
        frameLayout.setMinimumHeight((int) TypedValue.applyDimension(1, 100.0f, getResources().getDisplayMetrics()));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(iApplyDimension, iApplyDimension, iApplyDimension, iApplyDimension2);
        TextView textView = new TextView(this);
        textView.setText(soundTile2.name);
        textView.setTextColor(-1);
        textView.setTextSize(12.0f);
        textView.setTypeface(null, 1);
        textView.setGravity(1);
        textView.setMaxLines(2);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textView);
        int iApplyDimension3 = (int) TypedValue.applyDimension(1, 42.0f, getResources().getDisplayMetrics());
        FrameLayout frameLayout2 = new FrameLayout(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iApplyDimension3, iApplyDimension3);
        layoutParams.gravity = 1;
        layoutParams.topMargin = (int) TypedValue.applyDimension(1, 6.0f, getResources().getDisplayMetrics());
        frameLayout2.setLayoutParams(layoutParams);
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        TextView textView2 = new TextView(this);
        textView2.setGravity(17);
        textView2.setTextSize(20.0f);
        if (soundTile2.imagePath != null && !soundTile2.imagePath.isEmpty() && new File(soundTile2.imagePath).exists()) {
            Bitmap bitmapDecodeFile = BitmapFactory.decodeFile(soundTile2.imagePath);
            if (bitmapDecodeFile != null) {
                imageView.setImageBitmap(bitmapDecodeFile);
                imageView.setVisibility(0);
                textView2.setVisibility(8);
            } else {
                imageView.setVisibility(8);
                textView2.setVisibility(0);
                textView2.setText("▶");
            }
        } else {
            imageView.setVisibility(8);
            textView2.setVisibility(0);
            textView2.setText("▶");
            textView2.setTextColor(Color.parseColor("#FFD0BCFF"));
        }
        frameLayout2.addView(imageView);
        frameLayout2.addView(textView2);
        linearLayout.addView(frameLayout2);
        frameLayout.addView(linearLayout);
        int iApplyDimension4 = (int) TypedValue.applyDimension(1, 30.0f, getResources().getDisplayMetrics());
        TextView textView3 = new TextView(this);
        textView3.setLayoutParams(new FrameLayout.LayoutParams(iApplyDimension4, iApplyDimension4, 8388691));
        textView3.setGravity(17);
        textView3.setText("⚙");
        textView3.setTextColor(Color.parseColor("#FFD0BCFF"));
        textView3.setTextSize(12.0f);
        textView3.setBackgroundResource(R.drawable.tile_gear_selector);
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.46
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showChildTileMenu(soundTile, soundTile2, runnable);
            }
        });
        frameLayout.addView(textView3);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.47
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.playSound(soundTile2);
            }
        });
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showChildTileMenu(final SoundTile soundTile, final SoundTile soundTile2, final Runnable runnable) {
        new AlertDialog.Builder(this).setTitle(soundTile2.name).setItems(new String[]{"✏  Customize Sound", "✂  Trim Audio Waveform", "📤  Move to Main Soundboard", "🗑  Remove from Group"}, new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.48
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i != 0) {
                    if (i != 1) {
                        if (i == 2) {
                            soundTile.groupTiles.remove(soundTile2);
                            MainActivity.this.tiles.add(soundTile2);
                            MainActivity.this.saveTiles();
                            MainActivity.this.renderGrid();
                            runnable.run();
                            return;
                        }
                        if (i == 3) {
                            soundTile.groupTiles.remove(soundTile2);
                            MainActivity.this.saveTiles();
                            MainActivity.this.renderGrid();
                            runnable.run();
                            return;
                        }
                        return;
                    }
                    MainActivity.this.showTrimDialog(soundTile2);
                    return;
                }
                MainActivity.this.showEditDialog(soundTile2);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGroupContextMenu(final SoundTile soundTile) {
        String[] strArr = new String[6];
        strArr[0] = "📂  Open Group (" + (soundTile.groupTiles != null ? soundTile.groupTiles.size() : 0) + " sounds)";
        strArr[1] = "🔗  Export Sound Pack (.sndpack)";
        strArr[2] = "📦  Dissolve Group (Keep Sounds on Grid)";
        strArr[3] = "✏  Rename & Cover Image";
        strArr[4] = "🗑  Delete Group & Sounds";
        strArr[5] = "☑  Select";
        new AlertDialog.Builder(this).setTitle(soundTile.name).setItems(strArr, new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.49
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                switch (i) {
                    case Encoder.DEFAULT_AZTEC_LAYERS /* 0 */:
                        MainActivity.this.showGroupPopup(soundTile);
                        break;
                    case 1:
                        if (soundTile.groupTiles != null && !soundTile.groupTiles.isEmpty()) {
                            MainActivity.this.executePackCreationAndShare(soundTile.name, soundTile.groupTiles);
                            break;
                        }
                        break;
                    case 2:
                        MainActivity.this.unpackGroup(soundTile);
                        break;
                    case PDF417Common.MIN_ROWS_IN_BARCODE /* 3 */:
                        MainActivity.this.showGroupEditDialog(soundTile);
                        break;
                    case 4:
                        AlertDialog.Builder message = new AlertDialog.Builder(MainActivity.this).setTitle("Delete Group?").setMessage("Are you sure you want to delete '" + soundTile.name + "' and all sounds inside it?");
                        final SoundTile soundTile2 = soundTile;
                        message.setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.49.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface2, int i2) {
                                MainActivity.this.tiles.remove(soundTile2);
                                MainActivity.this.saveTiles();
                                MainActivity.this.renderGrid();
                            }
                        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
                        break;
                    case 5:
                        MainActivity.this.enterSelectionMode(soundTile.id);
                        break;
                }
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGroupEditDialog(final SoundTile soundTile) {
        if (soundTile != null && soundTile.isGroup) {
            this.editingTile = soundTile;
            View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_edit_group, (ViewGroup) null);
            final EditText editText = (EditText) viewInflate.findViewById(R.id.dialog_group_edit_name);
            editText.setText(soundTile.name);
            this.groupDialogIvPreview = (ImageView) viewInflate.findViewById(R.id.dialog_group_iv_preview);
            this.groupDialogIconFallback = (TextView) viewInflate.findViewById(R.id.dialog_group_icon_fallback);
            updateGroupDialogImageDisplay();
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(viewInflate);
            final AlertDialog alertDialogCreate = builder.create();
            if (alertDialogCreate.getWindow() != null) {
                alertDialogCreate.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            viewInflate.findViewById(R.id.dialog_group_btn_pick_img).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.50
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent("android.intent.action.GET_CONTENT");
                    intent.setType("image/*");
                    intent.addCategory("android.intent.category.OPENABLE");
                    MainActivity.this.startActivityForResult(Intent.createChooser(intent, "Select Group Cover Image"), MainActivity.REQ_PICK_IMAGE);
                }
            });
            viewInflate.findViewById(R.id.dialog_group_btn_remove_img).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.51
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    soundTile.imagePath = "";
                    MainActivity.this.updateGroupDialogImageDisplay();
                }
            });
            viewInflate.findViewById(R.id.dialog_group_btn_unpack).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.52
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                    MainActivity.this.unpackGroup(soundTile);
                }
            });
            viewInflate.findViewById(R.id.dialog_group_btn_delete).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.53
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.tiles.remove(soundTile);
                    MainActivity.this.saveTiles();
                    MainActivity.this.renderGrid();
                    alertDialogCreate.dismiss();
                }
            });
            viewInflate.findViewById(R.id.dialog_group_btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.54
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogCreate.dismiss();
                }
            });
            viewInflate.findViewById(R.id.dialog_group_btn_save).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.55
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = editText.getText().toString().trim();
                    if (strTrim.isEmpty()) {
                        strTrim = "Group";
                    }
                    soundTile.name = strTrim;
                    MainActivity.this.saveTiles();
                    MainActivity.this.renderGrid();
                    alertDialogCreate.dismiss();
                }
            });
            alertDialogCreate.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateGroupDialogImageDisplay() {
        Bitmap bitmapDecodeFile;
        if (this.editingTile != null && this.editingTile.imagePath != null && !this.editingTile.imagePath.isEmpty() && this.groupDialogIvPreview != null && new File(this.editingTile.imagePath).exists() && (bitmapDecodeFile = BitmapFactory.decodeFile(this.editingTile.imagePath)) != null) {
            this.groupDialogIvPreview.setImageBitmap(bitmapDecodeFile);
            this.groupDialogIvPreview.setVisibility(0);
            if (this.groupDialogIconFallback != null) {
                this.groupDialogIconFallback.setVisibility(8);
                return;
            }
            return;
        }
        if (this.groupDialogIvPreview != null) {
            this.groupDialogIvPreview.setVisibility(8);
        }
        if (this.groupDialogIconFallback != null) {
            this.groupDialogIconFallback.setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playSound(SoundTile soundTile) {
        MediaPlayer tmpMediaPlayer = null;
        if (soundTile != null) {
            try {
                AppLog.d("AUDIO", "Playing sound: [" + soundTile.name + "] id=" + soundTile.id + ", type=" + soundTile.audioType + ", path=" + soundTile.audioPath + ", res=" + soundTile.rawResName);
                synchronized (this.playerLock) {
                    if (soundTile.id != null && soundTile.id.equals(this.currentPlayingTileId) && this.currentPlayer != null) {
                        try {
                            if (this.currentPlayer.isPlaying()) {
                                this.currentPlayer.stop();
                            }
                            this.currentPlayer.reset();
                            this.currentPlayer.release();
                        } catch (Throwable th) {
                        }
                        this.currentPlayer = null;
                        this.currentPlayingTileId = null;
                        AppLog.d("AUDIO", "Stopped playing sound (toggle): [" + soundTile.name + "]");
                        return;
                    }
                    stopAllAudioQuiet();
                    if ("raw".equals(soundTile.audioType)) {
                        int identifier = getResources().getIdentifier(soundTile.rawResName, "raw", getPackageName());
                        if (identifier != 0) {
                            tmpMediaPlayer = MediaPlayer.create(this, identifier);
                        }
                    } else if ("file".equals(soundTile.audioType) && soundTile.audioPath != null && new File(soundTile.audioPath).exists()) {
                        tmpMediaPlayer = new MediaPlayer();
                        tmpMediaPlayer.setDataSource(soundTile.audioPath);
                        tmpMediaPlayer.prepare();
                    }
                    final MediaPlayer mediaPlayer = tmpMediaPlayer;
                    if (mediaPlayer != null) {
                        synchronized (this.playerLock) {
                            this.currentPlayer = mediaPlayer;
                            this.currentPlayingTileId = soundTile.id;
                        }
                        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.nopeprosonly.opensound.MainActivity.56
                            @Override // android.media.MediaPlayer.OnCompletionListener
                            public void onCompletion(MediaPlayer mediaPlayer2) {
                                synchronized (MainActivity.this.playerLock) {
                                    if (MainActivity.this.currentPlayer == mediaPlayer) {
                                        try {
                                            mediaPlayer.reset();
                                            mediaPlayer.release();
                                        } catch (Throwable th2) {
                                        }
                                        MainActivity.this.currentPlayer = null;
                                        MainActivity.this.currentPlayingTileId = null;
                                    }
                                }
                            }
                        });
                        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.nopeprosonly.opensound.MainActivity.57
                            @Override // android.media.MediaPlayer.OnErrorListener
                            public boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                                synchronized (MainActivity.this.playerLock) {
                                    if (MainActivity.this.currentPlayer == mediaPlayer) {
                                        try {
                                            mediaPlayer.reset();
                                            mediaPlayer.release();
                                        } catch (Throwable th2) {
                                        }
                                        MainActivity.this.currentPlayer = null;
                                        MainActivity.this.currentPlayingTileId = null;
                                    }
                                }
                                return true;
                            }
                        });
                        mediaPlayer.start();
                    }
                }
            } catch (Throwable th2) {
                th2.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addNewTile() {
        SoundTile soundTile = new SoundTile("t_" + System.currentTimeMillis(), "Sound #" + (this.tiles.size() + 1), "raw", "sound_coin", "", "");
        this.tiles.add(soundTile);
        saveTiles();
        renderGrid();
        showEditDialog(soundTile);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEditDialog(final SoundTile soundTile) {
        this.editingTile = soundTile;
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_edit_tile, (ViewGroup) null);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.dialog_edit_name);
        editText.setText(soundTile.name);
        this.dialogTvAudio = (TextView) viewInflate.findViewById(R.id.dialog_tv_audio_name);
        this.dialogIvPreview = (ImageView) viewInflate.findViewById(R.id.dialog_img_preview);
        updateDialogAudioDisplay();
        updateDialogImageDisplay();
        final Button button = (Button) viewInflate.findViewById(R.id.dialog_btn_test_audio);
        final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.58
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.dialogTestPlayer != null) {
                    try {
                        if (MainActivity.this.dialogTestPlayer.isPlaying()) {
                            MainActivity.this.dialogTestPlayer.stop();
                        }
                        MainActivity.this.dialogTestPlayer.release();
                    } catch (Throwable th) {
                    }
                    MainActivity.this.dialogTestPlayer = null;
                }
                if (button != null) {
                    button.setText("▶ Play");
                    button.setBackgroundResource(R.drawable.btn_action_bg);
                }
            }
        };
        viewInflate.findViewById(R.id.dialog_preset_coin).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.59
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                MainActivity.this.editingTile.audioType = "raw";
                MainActivity.this.editingTile.rawResName = "sound_coin";
                MainActivity.this.editingTile.audioPath = "";
                MainActivity.this.updateDialogAudioDisplay();
            }
        });
        viewInflate.findViewById(R.id.dialog_preset_laser).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.60
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                MainActivity.this.editingTile.audioType = "raw";
                MainActivity.this.editingTile.rawResName = "sound_laser";
                MainActivity.this.editingTile.audioPath = "";
                MainActivity.this.updateDialogAudioDisplay();
            }
        });
        viewInflate.findViewById(R.id.dialog_preset_chime).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.61
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                MainActivity.this.editingTile.audioType = "raw";
                MainActivity.this.editingTile.rawResName = "sound_chime";
                MainActivity.this.editingTile.audioPath = "";
                MainActivity.this.updateDialogAudioDisplay();
            }
        });
        viewInflate.findViewById(R.id.dialog_preset_horn).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.62
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                MainActivity.this.editingTile.audioType = "raw";
                MainActivity.this.editingTile.rawResName = "sound_horn";
                MainActivity.this.editingTile.audioPath = "";
                MainActivity.this.updateDialogAudioDisplay();
            }
        });
        viewInflate.findViewById(R.id.dialog_btn_pick_audio).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.63
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
                Intent intent = new Intent("android.intent.action.GET_CONTENT");
                intent.setType("audio/*");
                intent.addCategory("android.intent.category.OPENABLE");
                MainActivity.this.startActivityForResult(Intent.createChooser(intent, "Select Audio File"), MainActivity.REQ_PICK_AUDIO);
            }
        });
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.64
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (MainActivity.this.dialogTestPlayer != null) {
                        runnable.run();
                        return;
                    }
                    try {
                        if ("raw".equals(MainActivity.this.editingTile.audioType)) {
                            int identifier = MainActivity.this.getResources().getIdentifier(MainActivity.this.editingTile.rawResName, "raw", MainActivity.this.getPackageName());
                            MainActivity.this.dialogTestPlayer = MediaPlayer.create(MainActivity.this, identifier);
                        } else if (MainActivity.this.editingTile.audioPath != null && new File(MainActivity.this.editingTile.audioPath).exists()) {
                            MainActivity.this.dialogTestPlayer = new MediaPlayer();
                            MainActivity.this.dialogTestPlayer.setDataSource(MainActivity.this.editingTile.audioPath);
                            MainActivity.this.dialogTestPlayer.prepare();
                        }
                        if (MainActivity.this.dialogTestPlayer != null) {
                            button.setText("⏹ Stop");
                            button.setBackgroundResource(R.drawable.btn_stop_bg);
                            MediaPlayer mediaPlayer = MainActivity.this.dialogTestPlayer;
                            final Runnable runnable2 = runnable;
                            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.nopeprosonly.opensound.MainActivity.64.1
                                @Override // android.media.MediaPlayer.OnCompletionListener
                                public void onCompletion(MediaPlayer mediaPlayer2) {
                                    MainActivity.this.runOnUiThread(runnable2);
                                }
                            });
                            MediaPlayer mediaPlayer2 = MainActivity.this.dialogTestPlayer;
                            final Runnable runnable3 = runnable;
                            mediaPlayer2.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.nopeprosonly.opensound.MainActivity.64.2
                                @Override // android.media.MediaPlayer.OnErrorListener
                                public boolean onError(MediaPlayer mediaPlayer3, int i, int i2) {
                                    MainActivity.this.runOnUiThread(runnable3);
                                    return true;
                                }
                            });
                            MainActivity.this.dialogTestPlayer.start();
                        }
                    } catch (Throwable th) {
                        runnable.run();
                    }
                }
            });
            button.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.65
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action != 0) {
                        if (action == 1 || action == 3) {
                            view.setAlpha(1.0f);
                            return false;
                        }
                        return false;
                    }
                    view.setAlpha(0.65f);
                    return false;
                }
            });
        }
        Button button2 = (Button) viewInflate.findViewById(R.id.dialog_btn_trim_audio);
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.66
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    runnable.run();
                    MainActivity.this.showTrimDialog(MainActivity.this.editingTile);
                }
            });
            button2.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.67
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action != 0) {
                        if (action == 1 || action == 3) {
                            view.setAlpha(1.0f);
                            return false;
                        }
                        return false;
                    }
                    view.setAlpha(0.65f);
                    return false;
                }
            });
        }
        viewInflate.findViewById(R.id.dialog_btn_pick_img).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.68
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent intent = new Intent("android.intent.action.GET_CONTENT");
                intent.setType("image/*");
                intent.addCategory("android.intent.category.OPENABLE");
                MainActivity.this.startActivityForResult(Intent.createChooser(intent, "Select Picture"), MainActivity.REQ_PICK_IMAGE);
            }
        });
        viewInflate.findViewById(R.id.dialog_btn_remove_img).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.69
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.editingTile.imagePath = "";
                MainActivity.this.updateDialogImageDisplay();
            }
        });
        viewInflate.findViewById(R.id.dialog_btn_share_qr).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.70
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.currentDialog != null) {
                    MainActivity.this.currentDialog.dismiss();
                }
                MainActivity.this.broadcastTileViaAnimatedQr(soundTile);
            }
        });
        View viewFindViewById = viewInflate.findViewById(R.id.dialog_btn_share_nfc);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.71
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    byte[] audioBytesForTile = MainActivity.this.getAudioBytesForTile(soundTile);
                    if (audioBytesForTile != null && audioBytesForTile.length != 0) {
                        if (MainActivity.this.currentDialog != null) {
                            MainActivity.this.currentDialog.dismiss();
                        }
                        MainActivity.this.showNfcBeamDialog(soundTile.name, audioBytesForTile, 1);
                    }
                }
            });
        }
        viewInflate.findViewById(R.id.dialog_btn_save).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.72
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim = editText.getText().toString().trim();
                if (strTrim.isEmpty()) {
                    strTrim = "Sound Tile";
                }
                MainActivity.this.editingTile.name = strTrim;
                MainActivity.this.saveTiles();
                MainActivity.this.renderGrid();
                if (MainActivity.this.currentDialog != null) {
                    MainActivity.this.currentDialog.dismiss();
                }
            }
        });
        viewInflate.findViewById(R.id.dialog_btn_delete).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.73
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.tiles.remove(MainActivity.this.editingTile);
                MainActivity.this.saveTiles();
                MainActivity.this.renderGrid();
                if (MainActivity.this.currentDialog != null) {
                    MainActivity.this.currentDialog.dismiss();
                }
            }
        });
        viewInflate.findViewById(R.id.dialog_btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.74
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.loadTiles();
                if (MainActivity.this.currentDialog != null) {
                    MainActivity.this.currentDialog.dismiss();
                }
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(viewInflate);
        this.currentDialog = builder.create();
        this.currentDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.nopeprosonly.opensound.MainActivity.75
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                runnable.run();
            }
        });
        this.currentDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDialogAudioDisplay() {
        if (this.dialogTvAudio != null && this.editingTile != null) {
            if ("raw".equals(this.editingTile.audioType)) {
                this.dialogTvAudio.setText("Sound: Built-in (" + this.editingTile.rawResName.replace("sound_", "") + ")");
            } else if (this.editingTile.audioPath != null && !this.editingTile.audioPath.isEmpty()) {
                this.dialogTvAudio.setText("Sound: " + new File(this.editingTile.audioPath).getName());
            } else {
                this.dialogTvAudio.setText("Sound: None selected");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDialogImageDisplay() {
        Bitmap bitmapDecodeFile;
        if (this.dialogIvPreview != null && this.editingTile != null) {
            if (this.editingTile.imagePath != null && !this.editingTile.imagePath.isEmpty() && new File(this.editingTile.imagePath).exists() && (bitmapDecodeFile = BitmapFactory.decodeFile(this.editingTile.imagePath)) != null) {
                this.dialogIvPreview.setImageBitmap(bitmapDecodeFile);
            } else {
                this.dialogIvPreview.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTrimDialog(final SoundTile soundTile) {
        File file;
        int i;
        File file2;
        if (soundTile != null) {
            if ("raw".equals(soundTile.audioType)) {
                int identifier = getResources().getIdentifier(soundTile.rawResName, "raw", getPackageName());
                if (identifier == 0) {
                    file = null;
                } else {
                    try {
                        file2 = new File(getCacheDir(), "raw_" + soundTile.rawResName + ".wav");
                        if (!file2.exists() || file2.length() == 0) {
                            InputStream inputStreamOpenRawResource = getResources().openRawResource(identifier);
                            FileOutputStream fileOutputStream = new FileOutputStream(file2);
                            byte[] bArr = new byte[8192];
                            while (true) {
                                int i2 = inputStreamOpenRawResource.read(bArr);
                                if (i2 <= 0) {
                                    break;
                                } else {
                                    fileOutputStream.write(bArr, 0, i2);
                                }
                            }
                            fileOutputStream.flush();
                            fileOutputStream.close();
                            inputStreamOpenRawResource.close();
                        }
                        file = file2;
                    } catch (Throwable th) {
                        th.printStackTrace();
                        file = null;
                    }
                }
            } else if (!"file".equals(soundTile.audioType) || soundTile.audioPath == null) {
                file = null;
            } else {
                File file3 = new File(soundTile.audioPath);
                if (!file3.exists() || file3.length() <= 0) {
                    file = null;
                } else {
                    file = file3;
                }
            }
            if (file != null && file.exists()) {
                int duration = 0;
                try {
                    MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
                    mediaMetadataRetriever.setDataSource(file.getAbsolutePath());
                    String strExtractMetadata = mediaMetadataRetriever.extractMetadata(9);
                    duration = strExtractMetadata != null ? Integer.parseInt(strExtractMetadata) : 0;
                    mediaMetadataRetriever.release();
                } catch (Throwable th3) {
                }
                if (duration <= 0) {
                    try {
                        MediaPlayer mediaPlayer = new MediaPlayer();
                        mediaPlayer.setDataSource(file.getAbsolutePath());
                        mediaPlayer.prepare();
                        duration = mediaPlayer.getDuration();
                        mediaPlayer.release();
                        i = duration;
                    } catch (Throwable th4) {
                        i = duration;
                    }
                } else {
                    i = duration;
                }
                if (i > 100) {
                    View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_trim_audio, (ViewGroup) null);
                    ((TextView) viewInflate.findViewById(R.id.trim_tv_title)).setText("✂ Trim: " + soundTile.name);
                    ((TextView) viewInflate.findViewById(R.id.trim_tv_file_info)).setText("Source: " + file.getName() + " • Total: " + formatAudioTime(i));
                    final WaveformTrimView waveformTrimView = (WaveformTrimView) viewInflate.findViewById(R.id.trim_waveform_view);
                    waveformTrimView.setDuration(i);
                    waveformTrimView.setTrimRange(0, i);
                    float[] fArrExtractWaveformAmplitudes = extractWaveformAmplitudes(file, 90);
                    if (fArrExtractWaveformAmplitudes != null) {
                        waveformTrimView.setAmplitudes(fArrExtractWaveformAmplitudes);
                    } else {
                        waveformTrimView.setMockAmplitudes(90);
                    }
                    final TextView textView = (TextView) viewInflate.findViewById(R.id.trim_tv_duration_summary);
                    final TextView textView2 = (TextView) viewInflate.findViewById(R.id.trim_tv_start_label);
                    final TextView textView3 = (TextView) viewInflate.findViewById(R.id.trim_tv_end_label);
                    final Button button = (Button) viewInflate.findViewById(R.id.trim_btn_preview);
                    Button button2 = (Button) viewInflate.findViewById(R.id.trim_btn_stop_preview);
                    final Handler handler = new Handler(Looper.getMainLooper());
                    final Runnable[] runnableArr = new Runnable[1];
                    final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.76
                        @Override // java.lang.Runnable
                        public void run() {
                            handler.removeCallbacksAndMessages(null);
                            if (MainActivity.this.trimPlayerInstance != null) {
                                try {
                                    if (MainActivity.this.trimPlayerInstance.isPlaying()) {
                                        MainActivity.this.trimPlayerInstance.stop();
                                    }
                                    MainActivity.this.trimPlayerInstance.reset();
                                    MainActivity.this.trimPlayerInstance.release();
                                } catch (Throwable th5) {
                                }
                                MainActivity.this.trimPlayerInstance = null;
                            }
                            if (waveformTrimView != null) {
                                waveformTrimView.setPlayheadMs(-1);
                            }
                            if (button != null) {
                                button.setText("▶ Preview Selection");
                                button.setBackgroundResource(R.drawable.btn_action_bg);
                            }
                        }
                    };
                    runnableArr[0] = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.77
                        @Override // java.lang.Runnable
                        public void run() {
                            if (MainActivity.this.trimPlayerInstance != null) {
                                try {
                                    if (MainActivity.this.trimPlayerInstance.isPlaying()) {
                                        int currentPosition = MainActivity.this.trimPlayerInstance.getCurrentPosition();
                                        if (currentPosition >= waveformTrimView.getEndMs()) {
                                            runnable.run();
                                        } else {
                                            waveformTrimView.setPlayheadMs(currentPosition);
                                            handler.postDelayed(runnableArr[0], 25L);
                                        }
                                    } else {
                                        waveformTrimView.setPlayheadMs(-1);
                                    }
                                    return;
                                } catch (Throwable th5) {
                                    waveformTrimView.setPlayheadMs(-1);
                                    return;
                                }
                            }
                            waveformTrimView.setPlayheadMs(-1);
                        }
                    };
                    final Runnable runnable2 = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.78
                        @Override // java.lang.Runnable
                        public void run() {
                            int startMs = waveformTrimView.getStartMs();
                            int endMs = waveformTrimView.getEndMs();
                            int i3 = endMs - startMs;
                            if (textView2 != null) {
                                textView2.setText("Start: " + MainActivity.formatAudioTime(startMs));
                            }
                            if (textView3 != null) {
                                textView3.setText("End: " + MainActivity.formatAudioTime(endMs));
                            }
                            if (textView == null) {
                                return;
                            }
                            textView.setText("Selected: " + MainActivity.formatAudioTime(i3) + " (From " + MainActivity.formatAudioTime(startMs) + " to " + MainActivity.formatAudioTime(endMs) + ")");
                        }
                    };
                    runnable2.run();
                    waveformTrimView.setOnTrimChangeListener(new WaveformTrimView.OnTrimChangeListener() { // from class: com.nopeprosonly.opensound.MainActivity.79
                        @Override // com.nopeprosonly.opensound.WaveformTrimView.OnTrimChangeListener
                        public void onTrimChanged(int i3, int i4, boolean z) {
                            if (z) {
                                runnable.run();
                            }
                            runnable2.run();
                        }
                    });
                    View viewFindViewById = viewInflate.findViewById(R.id.trim_btn_start_minus);
                    if (viewFindViewById != null) {
                        viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.80
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                                waveformTrimView.setTrimRange(waveformTrimView.getStartMs() - 100, waveformTrimView.getEndMs());
                                runnable2.run();
                            }
                        });
                    }
                    View viewFindViewById2 = viewInflate.findViewById(R.id.trim_btn_start_plus);
                    if (viewFindViewById2 != null) {
                        viewFindViewById2.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.81
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                                waveformTrimView.setTrimRange(waveformTrimView.getStartMs() + 100, waveformTrimView.getEndMs());
                                runnable2.run();
                            }
                        });
                    }
                    View viewFindViewById3 = viewInflate.findViewById(R.id.trim_btn_end_minus);
                    if (viewFindViewById3 != null) {
                        viewFindViewById3.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.82
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                                waveformTrimView.setTrimRange(waveformTrimView.getStartMs(), waveformTrimView.getEndMs() - 100);
                                runnable2.run();
                            }
                        });
                    }
                    View viewFindViewById4 = viewInflate.findViewById(R.id.trim_btn_end_plus);
                    if (viewFindViewById4 != null) {
                        viewFindViewById4.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.83
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                                waveformTrimView.setTrimRange(waveformTrimView.getStartMs(), waveformTrimView.getEndMs() + 100);
                                runnable2.run();
                            }
                        });
                    }
                    View viewFindViewById5 = viewInflate.findViewById(R.id.trim_btn_reset);
                    if (viewFindViewById5 != null) {
                        final int i3 = i;
                        viewFindViewById5.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.84
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                                waveformTrimView.setTrimRange(0, i3);
                                runnable2.run();
                            }
                        });
                    }
                    final File file4 = file;
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.85
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            if (MainActivity.this.trimPlayerInstance != null) {
                                runnable.run();
                                return;
                            }
                            try {
                                int startMs = waveformTrimView.getStartMs();
                                int endMs = waveformTrimView.getEndMs() - startMs;
                                if (endMs > 50) {
                                    MediaPlayer mediaPlayer2 = new MediaPlayer();
                                    mediaPlayer2.setDataSource(file4.getAbsolutePath());
                                    mediaPlayer2.prepare();
                                    mediaPlayer2.seekTo(startMs);
                                    final Runnable runnable3 = runnable;
                                    mediaPlayer2.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.nopeprosonly.opensound.MainActivity.85.1
                                        @Override // android.media.MediaPlayer.OnCompletionListener
                                        public void onCompletion(MediaPlayer mediaPlayer3) {
                                            MainActivity.this.runOnUiThread(runnable3);
                                        }
                                    });
                                    final Runnable runnable4 = runnable;
                                    mediaPlayer2.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.nopeprosonly.opensound.MainActivity.85.2
                                        @Override // android.media.MediaPlayer.OnErrorListener
                                        public boolean onError(MediaPlayer mediaPlayer3, int i4, int i5) {
                                            MainActivity.this.runOnUiThread(runnable4);
                                            return true;
                                        }
                                    });
                                    MainActivity.this.trimPlayerInstance = mediaPlayer2;
                                    button.setText("⏹ Stop");
                                    button.setBackgroundResource(R.drawable.btn_stop_bg);
                                    waveformTrimView.setPlayheadMs(startMs);
                                    mediaPlayer2.start();
                                    handler.post(runnableArr[0]);
                                    handler.postDelayed(runnable, endMs);
                                }
                            } catch (Throwable th5) {
                                runnable.run();
                            }
                        }
                    });
                    if (button2 != null) {
                        button2.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.86
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                runnable.run();
                            }
                        });
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setView(viewInflate);
                    final AlertDialog alertDialogCreate = builder.create();
                    if (alertDialogCreate.getWindow() != null) {
                        alertDialogCreate.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                    }
                    viewInflate.findViewById(R.id.trim_btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.87
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            runnable.run();
                            alertDialogCreate.dismiss();
                        }
                    });
                    final File file5 = file;
                    viewInflate.findViewById(R.id.trim_btn_save).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.88
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            runnable.run();
                            int startMs = waveformTrimView.getStartMs();
                            int endMs = waveformTrimView.getEndMs();
                            if (endMs > startMs + 50) {
                                File file6 = new File(MainActivity.this.getFilesDir(), "custom_audio");
                                file6.mkdirs();
                                File file7 = new File(file6, "trimmed_" + soundTile.id + "_" + System.currentTimeMillis() + ".wav");
                                if (MainActivity.trimAudio(file5, file7, startMs, endMs) && file7.exists() && file7.length() > 44) {
                                    soundTile.audioType = "file";
                                    soundTile.audioPath = file7.getAbsolutePath();
                                    soundTile.rawResName = "";
                                    MainActivity.this.updateDialogAudioDisplay();
                                    MainActivity.this.saveTiles();
                                    MainActivity.this.renderGrid();
                                    alertDialogCreate.dismiss();
                                }
                            }
                        }
                    });
                    alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.nopeprosonly.opensound.MainActivity.89
                        @Override // android.content.DialogInterface.OnDismissListener
                        public void onDismiss(DialogInterface dialogInterface) {
                            runnable.run();
                        }
                    });
                    alertDialogCreate.show();
                }
            }
        }
    }

    private static float[] extractWaveformAmplitudes(File file, int i) {
        RandomAccessFile randomAccessFile = null;
        long j;
        long filePointer;
        int iReverseBytes;
        if (file == null || !file.exists() || i <= 0 || !isWavFile(file)) {
            return null;
        }
        try {
            randomAccessFile = new RandomAccessFile(file, "r");
            byte[] bArr = new byte[12];
            randomAccessFile.readFully(bArr);
            if (bArr[0] != 82 || bArr[1] != 73 || bArr[2] != 70 || bArr[3] != 70 || bArr[8] != 87 || bArr[9] != 65 || bArr[10] != 86 || bArr[11] != 69) {
                return null;
            }
            int iReverseBytes2 = 16;
            int i2 = 2;
            while (true) {
                if (randomAccessFile.getFilePointer() >= randomAccessFile.length() - 8) {
                    j = 0;
                    filePointer = -1;
                    break;
                }
                byte[] bArr2 = new byte[4];
                randomAccessFile.readFully(bArr2);
                int iReverseBytes3 = Integer.reverseBytes(randomAccessFile.readInt());
                long filePointer2 = randomAccessFile.getFilePointer() + ((long) iReverseBytes3);
                String str = new String(bArr2);
                if ("fmt ".equals(str)) {
                    Short.reverseBytes(randomAccessFile.readShort());
                    int iReverseBytes4 = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                    Integer.reverseBytes(randomAccessFile.readInt());
                    Integer.reverseBytes(randomAccessFile.readInt());
                    iReverseBytes = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                    iReverseBytes2 = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                } else {
                    if ("data".equals(str)) {
                        j = iReverseBytes3;
                        filePointer = randomAccessFile.getFilePointer();
                        break;
                    }
                    iReverseBytes = i2;
                }
                randomAccessFile.seek(filePointer2);
                i2 = iReverseBytes;
            }
            if (filePointer < 0 || j <= 0 || i2 <= 0 || iReverseBytes2 != 16) {
                return null;
            }
            float[] fArr = new float[i];
            long j2 = j / ((long) i);
            if (j2 < i2) {
                j2 = i2;
            }
            float f = 1.0f;
            byte[] bArr3 = new byte[Math.min(512, (int) Math.max(i2, j2))];
            int i3 = 0;
            while (i3 < i) {
                long j3 = ((((long) i3) * j) / ((long) i)) + filePointer;
                randomAccessFile.seek(j3 - (j3 % ((long) i2)));
                int i4 = randomAccessFile.read(bArr3);
                int i5 = 0;
                if (i4 >= 2) {
                    int i6 = 0;
                    while (i6 <= i4 - 2) {
                        int iAbs = Math.abs((int) ((short) ((bArr3[i6] & 255) | (bArr3[i6 + 1] << 8))));
                        if (iAbs <= i5) {
                            iAbs = i5;
                        }
                        i6 += i2;
                        i5 = iAbs;
                    }
                }
                float f2 = i5 / 32768.0f;
                fArr[i3] = f2;
                if (f2 <= f) {
                    f2 = f;
                }
                i3++;
                f = f2;
            }
            float f3 = f > 0.05f ? 1.0f / f : 1.0f;
            int i7 = 0;
            while (true) {
                int i8 = i7;
                if (i8 >= i) {
                    break;
                }
                float f4 = fArr[i8] * f3;
                if (f4 < 0.12f) {
                    f4 = 0.12f;
                }
                if (f4 > 1.0f) {
                    f4 = 1.0f;
                }
                fArr[i8] = f4;
                i7 = i8 + 1;
            }
            return fArr;
        } catch (Throwable th4) {
            th4.printStackTrace();
            return null;
        } finally {
            if (randomAccessFile != null) {
                try {
                    randomAccessFile.close();
                } catch (Throwable th3) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String formatAudioTime(int i) {
        if (i < 0) {
            i = 0;
        }
        int i2 = i / 1000;
        return String.format("%02d:%02d.%d", Integer.valueOf(i2 / 60), Integer.valueOf(i2 % 60), Integer.valueOf((i % 1000) / 100));
    }

    private static boolean isWavFile(File file) {
        FileInputStream fileInputStream = null;
        if (file == null || !file.exists() || file.length() < 44) {
            return false;
        }
        try {
            fileInputStream = new FileInputStream(file);
            byte[] bArr = new byte[12];
            if (fileInputStream.read(bArr) >= 12) {
                return bArr[0] == 82 && bArr[1] == 73 && bArr[2] == 70 && bArr[3] == 70 && bArr[8] == 87 && bArr[9] == 65 && bArr[10] == 86 && bArr[11] == 69;
            }
            return false;
        } catch (Throwable th) {
            return false;
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                }
            }
        }
    }

    private static boolean trimWavFile(File file, File file2, int i, int i2) {
        FileOutputStream fileOutputStream = null;
        RandomAccessFile randomAccessFile = null;
        DataOutputStream dataOutputStream = null;
        long filePointer;
        int i3;
        int iReverseBytes;
        int iReverseBytes2;
        int iReverseBytes3;
        int iReverseBytes4;
        try {
            randomAccessFile = new RandomAccessFile(file, "r");
            byte[] bArr = new byte[12];
            randomAccessFile.readFully(bArr);
            if (bArr[0] != 82 || bArr[1] != 73 || bArr[2] != 70 || bArr[3] != 70 || bArr[8] != 87 || bArr[9] != 65 || bArr[10] != 86 || bArr[11] != 69) {
                return false;
            }
            int i4 = 1;
            int i5 = AcousticBackchannel.SAMPLE_RATE;
            int i6 = 16;
            int i7 = 0;
            int iReverseBytes5 = 2;
            long j = 0;
            while (true) {
                if (randomAccessFile.getFilePointer() >= randomAccessFile.length() - 8) {
                    filePointer = -1;
                    break;
                }
                byte[] bArr2 = new byte[4];
                randomAccessFile.readFully(bArr2);
                int iReverseBytes6 = Integer.reverseBytes(randomAccessFile.readInt());
                long filePointer2 = ((long) iReverseBytes6) + randomAccessFile.getFilePointer();
                String str = new String(bArr2);
                if ("fmt ".equals(str)) {
                    Short.reverseBytes(randomAccessFile.readShort());
                    iReverseBytes4 = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                    iReverseBytes3 = Integer.reverseBytes(randomAccessFile.readInt());
                    iReverseBytes = Integer.reverseBytes(randomAccessFile.readInt());
                    iReverseBytes5 = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                    iReverseBytes2 = Short.reverseBytes(randomAccessFile.readShort()) & 65535;
                } else {
                    if ("data".equals(str)) {
                        j = iReverseBytes6;
                        filePointer = randomAccessFile.getFilePointer();
                        break;
                    }
                    iReverseBytes = i7;
                    iReverseBytes2 = i6;
                    iReverseBytes3 = i5;
                    iReverseBytes4 = i4;
                }
                randomAccessFile.seek(filePointer2);
                i7 = iReverseBytes;
                i6 = iReverseBytes2;
                i5 = iReverseBytes3;
                i4 = iReverseBytes4;
            }
            if (filePointer < 0 || i7 <= 0 || iReverseBytes5 <= 0) {
                return false;
            }
            long j2 = (((long) i) * ((long) i7)) / 1000;
            long j3 = j2 - (j2 % ((long) iReverseBytes5));
            long j4 = j3 < 0 ? 0L : j3;
            long j5 = (((long) i2) * ((long) i7)) / 1000;
            long jMin = j5 - (j5 % ((long) iReverseBytes5));
            if (jMin > j) {
                jMin = j;
            }
            if (jMin <= j4) {
                jMin = Math.min(j, ((long) (iReverseBytes5 * 100)) + j4);
            }
            long j6 = jMin - j4;
            fileOutputStream = new FileOutputStream(file2);
            dataOutputStream = new DataOutputStream(fileOutputStream);
            dataOutputStream.writeBytes("RIFF");
            dataOutputStream.writeInt(Integer.reverseBytes((int) (36 + j6)));
            dataOutputStream.writeBytes("WAVE");
            dataOutputStream.writeBytes("fmt ");
            dataOutputStream.writeInt(Integer.reverseBytes(16));
            dataOutputStream.writeShort(Short.reverseBytes((short) 1));
            dataOutputStream.writeShort(Short.reverseBytes((short) i4));
            dataOutputStream.writeInt(Integer.reverseBytes(i5));
            dataOutputStream.writeInt(Integer.reverseBytes(i7));
            dataOutputStream.writeShort(Short.reverseBytes((short) iReverseBytes5));
            dataOutputStream.writeShort(Short.reverseBytes((short) i6));
            dataOutputStream.writeBytes("data");
            dataOutputStream.writeInt(Integer.reverseBytes((int) j6));
            randomAccessFile.seek(filePointer + j4);
            byte[] bArr3 = new byte[8192];
            long j7 = j6;
            while (j7 > 0 && (i3 = randomAccessFile.read(bArr3, 0, (int) Math.min(bArr3.length, j7))) > 0) {
                dataOutputStream.write(bArr3, 0, i3);
                j7 -= (long) i3;
            }
            dataOutputStream.flush();
            return true;
        } catch (Throwable th10) {
            th10.printStackTrace();
            return false;
        } finally {
            if (dataOutputStream != null) {
                try {
                    dataOutputStream.close();
                } catch (Throwable th7) {
                }
            }
            if (fileOutputStream != null) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th8) {
                }
            }
            if (randomAccessFile != null) {
                try {
                    randomAccessFile.close();
                } catch (Throwable th9) {
                }
            }
        }
    }

    private static boolean decodeAndTrimToWav(File file, File file2, int i, int i2) {
        File file3 = null;
        MediaExtractor mediaExtractor = null;
        MediaCodec mediaCodec = null;
        FileOutputStream fileOutputStream = null;
        long length;
        boolean z;
        int iDequeueInputBuffer;
        try {
            mediaExtractor = new MediaExtractor();
            mediaExtractor.setDataSource(file.getAbsolutePath());
            MediaFormat mediaFormat = null;
            int i3 = 0;
            while (true) {
                if (i3 < mediaExtractor.getTrackCount()) {
                    MediaFormat trackFormat = mediaExtractor.getTrackFormat(i3);
                    String string = trackFormat.getString("mime");
                    if (string != null && string.startsWith("audio/")) {
                        mediaFormat = trackFormat;
                        break;
                    }
                    i3++;
                } else {
                    i3 = -1;
                    break;
                }
            }
            if (i3 < 0 || mediaFormat == null) {
                return false;
            }
            mediaExtractor.selectTrack(i3);
            String string2 = mediaFormat.getString("mime");
            int integer = mediaFormat.getInteger("sample-rate");
            int integer2 = mediaFormat.getInteger("channel-count");
            int i4 = integer2 * 2;
            int i5 = integer * i4;
            long j = ((long) i) * 1000;
            long j2 = ((long) i2) * 1000;
            mediaExtractor.seekTo(j, 0);
            mediaCodec = MediaCodec.createDecoderByType(string2);
            mediaCodec.configure(mediaFormat, (Surface) null, (MediaCrypto) null, 0);
            mediaCodec.start();
            file3 = new File(file2.getParentFile(), "tmp_" + System.currentTimeMillis() + ".pcm");
            fileOutputStream = new FileOutputStream(file3);
            ByteBuffer[] inputBuffers = mediaCodec.getInputBuffers();
            ByteBuffer[] outputBuffers2 = mediaCodec.getOutputBuffers();
            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            boolean z2 = false;
            long j3 = 0;
            boolean z3 = false;
            int i6 = i5;
            int i7 = i4;
            while (!z2) {
                if (!z3 && (iDequeueInputBuffer = mediaCodec.dequeueInputBuffer(10000L)) >= 0) {
                    int sampleData = mediaExtractor.readSampleData(inputBuffers[iDequeueInputBuffer], 0);
                    if (sampleData < 0) {
                        mediaCodec.queueInputBuffer(iDequeueInputBuffer, 0, 0, 0L, 4);
                        z3 = true;
                    } else {
                        mediaCodec.queueInputBuffer(iDequeueInputBuffer, 0, sampleData, mediaExtractor.getSampleTime(), 0);
                        mediaExtractor.advance();
                    }
                }
                int iDequeueOutputBuffer = mediaCodec.dequeueOutputBuffer(bufferInfo, 10000L);
                if (iDequeueOutputBuffer >= 0) {
                    ByteBuffer byteBuffer = outputBuffers2[iDequeueOutputBuffer];
                    if (bufferInfo.size <= 0 || bufferInfo.presentationTimeUs < j) {
                        length = j3;
                        z = z2;
                    } else if (bufferInfo.presentationTimeUs > j2) {
                        z = true;
                        length = j3;
                    } else {
                        byte[] bArr = new byte[bufferInfo.size];
                        byteBuffer.position(bufferInfo.offset);
                        byteBuffer.limit(bufferInfo.offset + bufferInfo.size);
                        byteBuffer.get(bArr);
                        fileOutputStream.write(bArr);
                        length = ((long) bArr.length) + j3;
                        z = z2;
                    }
                    mediaCodec.releaseOutputBuffer(iDequeueOutputBuffer, false);
                    if ((bufferInfo.flags & 4) != 0) {
                        z2 = true;
                        j3 = length;
                    } else {
                        j3 = length;
                        z2 = z;
                    }
                } else if (iDequeueOutputBuffer == -3) {
                    outputBuffers2 = mediaCodec.getOutputBuffers();
                } else if (iDequeueOutputBuffer == -2) {
                    MediaFormat outputFormat = mediaCodec.getOutputFormat();
                    int integer3 = outputFormat.containsKey("sample-rate") ? outputFormat.getInteger("sample-rate") : integer;
                    if (outputFormat.containsKey("channel-count")) {
                        int integer4 = outputFormat.getInteger("channel-count");
                        int i8 = integer4 * 2;
                        i6 = integer3 * i8;
                        i7 = i8;
                        integer2 = integer4;
                        integer = integer3;
                    } else {
                        integer = integer3;
                    }
                }
            }
            fileOutputStream.flush();
            fileOutputStream.close();
            fileOutputStream = null;
            DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file2));
            dataOutputStream.writeBytes("RIFF");
            dataOutputStream.writeInt(Integer.reverseBytes((int) (36 + j3)));
            dataOutputStream.writeBytes("WAVE");
            dataOutputStream.writeBytes("fmt ");
            dataOutputStream.writeInt(Integer.reverseBytes(16));
            dataOutputStream.writeShort(Short.reverseBytes((short) 1));
            dataOutputStream.writeShort(Short.reverseBytes((short) integer2));
            dataOutputStream.writeInt(Integer.reverseBytes(integer));
            dataOutputStream.writeInt(Integer.reverseBytes(i6));
            dataOutputStream.writeShort(Short.reverseBytes((short) i7));
            dataOutputStream.writeShort(Short.reverseBytes((short) 16));
            dataOutputStream.writeBytes("data");
            dataOutputStream.writeInt(Integer.reverseBytes((int) j3));
            FileInputStream fileInputStream = new FileInputStream(file3);
            byte[] bArr2 = new byte[8192];
            while (true) {
                int i9 = fileInputStream.read(bArr2);
                if (i9 <= 0) {
                    break;
                }
                dataOutputStream.write(bArr2, 0, i9);
            }
            fileInputStream.close();
            dataOutputStream.flush();
            dataOutputStream.close();
            return true;
        } catch (Throwable th) {
            th.printStackTrace();
            return false;
        } finally {
            if (fileOutputStream != null) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th6) {
                }
            }
            if (mediaCodec != null) {
                try {
                    mediaCodec.stop();
                    mediaCodec.release();
                } catch (Throwable th7) {
                }
            }
            if (mediaExtractor != null) {
                try {
                    mediaExtractor.release();
                } catch (Throwable th8) {
                }
            }
            if (file3 != null && file3.exists()) {
                file3.delete();
            }
        }
    }

    public static boolean trimAudio(File file, File file2, int i, int i2) {
        if (isWavFile(file) && trimWavFile(file, file2, i, i2)) {
            return true;
        }
        return decodeAndTrimToWav(file, file2, i, i2);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && intent != null && intent.getData() != null) {
            Uri data = intent.getData();
            if (i == REQ_PICK_SNDPACK) {
                try {
                    InputStream inputStreamOpenStreamFromUri = openStreamFromUri(data);
                    if (inputStreamOpenStreamFromUri != null) {
                        String lastPathSegment = data.getLastPathSegment();
                        if (lastPathSegment == null) {
                            lastPathSegment = "Picked File";
                        }
                        importSndpackStream(inputStreamOpenStreamFromUri, lastPathSegment);
                        return;
                    }
                    return;
                } catch (Throwable th) {
                    return;
                }
            }
            if (this.editingTile != null) {
                if (i == REQ_PICK_AUDIO) {
                    try {
                        File file = new File(getFilesDir(), "sounds");
                        file.mkdirs();
                        File file2 = new File(file, "sound_" + this.editingTile.id + "_" + System.currentTimeMillis() + ".dat");
                        InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(data);
                        FileOutputStream fileOutputStream = new FileOutputStream(file2);
                        byte[] bArr = new byte[8192];
                        while (true) {
                            int i3 = inputStreamOpenInputStream.read(bArr);
                            if (i3 > 0) {
                                fileOutputStream.write(bArr, 0, i3);
                            } else {
                                inputStreamOpenInputStream.close();
                                fileOutputStream.close();
                                this.editingTile.audioType = "file";
                                this.editingTile.audioPath = file2.getAbsolutePath();
                                updateDialogAudioDisplay();
                                return;
                            }
                        }
                    } catch (Throwable th2) {
                    }
                } else if (i == REQ_PICK_IMAGE) {
                    try {
                        File file3 = new File(getFilesDir(), "images");
                        file3.mkdirs();
                        File file4 = new File(file3, "img_" + this.editingTile.id + "_" + System.currentTimeMillis() + ".png");
                        InputStream inputStreamOpenInputStream2 = getContentResolver().openInputStream(data);
                        FileOutputStream fileOutputStream2 = new FileOutputStream(file4);
                        byte[] bArr2 = new byte[8192];
                        while (true) {
                            int i4 = inputStreamOpenInputStream2.read(bArr2);
                            if (i4 <= 0) {
                                break;
                            } else {
                                fileOutputStream2.write(bArr2, 0, i4);
                            }
                        }
                        inputStreamOpenInputStream2.close();
                        fileOutputStream2.close();
                        this.editingTile.imagePath = file4.getAbsolutePath();
                        if (this.editingTile.isGroup) {
                            updateGroupDialogImageDisplay();
                        } else {
                            updateDialogImageDisplay();
                        }
                    } catch (Throwable th3) {
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte[] getAudioBytesForTile(SoundTile soundTile) {
        try {
            if ("raw".equals(soundTile.audioType)) {
                int identifier = getResources().getIdentifier(soundTile.rawResName, "raw", getPackageName());
                if (identifier != 0) {
                    InputStream inputStreamOpenRawResource = getResources().openRawResource(identifier);
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    while (true) {
                        int i = inputStreamOpenRawResource.read(bArr);
                        if (i != -1) {
                            byteArrayOutputStream.write(bArr, 0, i);
                        } else {
                            inputStreamOpenRawResource.close();
                            return byteArrayOutputStream.toByteArray();
                        }
                    }
                }
            } else if ("file".equals(soundTile.audioType) && soundTile.audioPath != null) {
                File file = new File(soundTile.audioPath);
                if (file.exists()) {
                    FileInputStream fileInputStream = new FileInputStream(file);
                    ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
                    byte[] bArr2 = new byte[4096];
                    while (true) {
                        int i2 = fileInputStream.read(bArr2);
                        if (i2 != -1) {
                            byteArrayOutputStream2.write(bArr2, 0, i2);
                        } else {
                            fileInputStream.close();
                            return byteArrayOutputStream2.toByteArray();
                        }
                    }
                }
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        return null;
    }

    private Bitmap renderMatrixToBitmap(BitMatrix bitMatrix) {
        int i;
        if (bitMatrix == null) {
            return null;
        }
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        int iMax = Math.max(2, 380 / width);
        int i2 = width * iMax;
        int i3 = height * iMax;
        int[] iArr = new int[i2 * i3];
        for (int i4 = 0; i4 < height; i4++) {
            int i5 = i4 * iMax;
            for (int i6 = 0; i6 < width; i6++) {
                if (bitMatrix.get(i6, i4)) {
                    i = -16777216;
                } else {
                    i = -1;
                }
                int i7 = i6 * iMax;
                for (int i8 = 0; i8 < iMax; i8++) {
                    int i9 = ((i5 + i8) * i2) + i7;
                    for (int i10 = 0; i10 < iMax; i10++) {
                        iArr[i9 + i10] = i;
                    }
                }
            }
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i2, i3, Bitmap.Config.RGB_565);
        bitmapCreateBitmap.setPixels(iArr, 0, i2, 0, 0, i2, i3);
        return bitmapCreateBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bitmap renderRgbMatrixToBitmap(BitMatrix bitMatrix, BitMatrix bitMatrix2, BitMatrix bitMatrix3) {
        int width;
        int height;
        if (bitMatrix != null) {
            width = bitMatrix.getWidth();
        } else if (bitMatrix2 != null) {
            width = bitMatrix2.getWidth();
        } else {
            width = bitMatrix3 != null ? bitMatrix3.getWidth() : 0;
        }
        if (bitMatrix != null) {
            height = bitMatrix.getHeight();
        } else if (bitMatrix2 != null) {
            height = bitMatrix2.getHeight();
        } else {
            height = bitMatrix3 != null ? bitMatrix3.getHeight() : 0;
        }
        if (width == 0 || height == 0) {
            return null;
        }
        int iMax = Math.max(2, 380 / width);
        int i = width * iMax;
        int i2 = height * iMax;
        int[] iArr = new int[i * i2];
        for (int i3 = 0; i3 < height; i3++) {
            int i4 = i3 * iMax;
            for (int i5 = 0; i5 < width; i5++) {
                int i6 = (((bitMatrix2 == null || !bitMatrix2.get(i5, i3)) ? 255 : 0) << 8) | (((bitMatrix == null || !bitMatrix.get(i5, i3)) ? 255 : 0) << 16) | (-16777216) | ((bitMatrix3 == null || !bitMatrix3.get(i5, i3)) ? 255 : 0);
                int i7 = i5 * iMax;
                for (int i8 = 0; i8 < iMax; i8++) {
                    int i9 = ((i4 + i8) * i) + i7;
                    for (int i10 = 0; i10 < iMax; i10++) {
                        iArr[i9 + i10] = i6;
                    }
                }
            }
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.RGB_565);
        bitmapCreateBitmap.setPixels(iArr, 0, i, 0, 0, i, i2);
        return bitmapCreateBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastTileViaAnimatedQr(final SoundTile soundTile) {
        final byte[] audioBytesForTile = getAudioBytesForTile(soundTile);
        if (audioBytesForTile != null && audioBytesForTile.length != 0) {
            if (this.qrEncodePool != null) {
                try {
                    this.qrEncodePool.shutdownNow();
                } catch (Throwable th) {
                }
                this.qrEncodePool = null;
            }
            final ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(Math.max(4, Runtime.getRuntime().availableProcessors()));
            this.qrEncodePool = executorServiceNewFixedThreadPool;
            executorServiceNewFixedThreadPool.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.90
                @Override // java.lang.Runnable
                public void run() {
                    int i = 0;
                    byte[] bArr = audioBytesForTile;
                    String str;
                    String str2;
                    try {
                        CRC32 crc32 = new CRC32();
                        crc32.update(audioBytesForTile);
                        long value = crc32.getValue();
                        String hexString = Long.toHexString(System.currentTimeMillis() & 268435455);
                        String strEncode = Uri.encode(soundTile.name);
                        byte[] bArr2 = audioBytesForTile;
                        try {
                            Deflater deflater = new Deflater(9);
                            deflater.setInput(audioBytesForTile);
                            deflater.finish();
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(audioBytesForTile.length);
                            byte[] bArr3 = new byte[8192];
                            while (!deflater.finished()) {
                                byteArrayOutputStream.write(bArr3, 0, deflater.deflate(bArr3));
                            }
                            deflater.end();
                            byte[] byteArray = byteArrayOutputStream.toByteArray();
                            if (byteArray.length >= ((double) audioBytesForTile.length) * 0.95d) {
                                i = 0;
                                bArr = bArr2;
                            } else {
                                i = 1;
                                bArr = byteArray;
                            }
                        } catch (Throwable th2) {
                            th2.printStackTrace();
                            i = 0;
                            bArr = bArr2;
                        }
                        int iMax = Math.max(1, (int) Math.ceil(((double) bArr.length) / ((double) 250)));
                        byte[][] bArr4 = new byte[iMax][];
                        for (int i2 = 0; i2 < iMax; i2++) {
                            int i3 = i2 * 250;
                            int iMin = Math.min(i3 + 250, bArr.length) - i3;
                            bArr4[i2] = new byte[250];
                            System.arraycopy(bArr, i3, bArr4[i2], 0, iMin);
                        }
                        final int iCeil = (int) Math.ceil(((double) iMax) / ((double) 12));
                        final ArrayList arrayList = new ArrayList();
                        ArrayList arrayList2 = new ArrayList();
                        String str3 = "";
                        for (int i4 = 0; i4 < iCeil; i4++) {
                            int i5 = i4 * 12;
                            int iMax2 = Math.max(1, (int) Math.ceil(((double) Math.min(12, iMax - i5)) / 3.0d));
                            byte[][] bArr5 = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, iMax2, 250);
                            byte[][] bArr6 = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, iMax2, 250);
                            byte[][] bArr7 = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, iMax2, 250);
                            boolean[] zArr = new boolean[iMax2];
                            boolean[] zArr2 = new boolean[iMax2];
                            boolean[] zArr3 = new boolean[iMax2];
                            for (int i6 = 0; i6 < iMax2; i6++) {
                                int i7 = i5 + (i6 * 3);
                                int i8 = (i6 * 3) + i5 + 1;
                                int i9 = (i6 * 3) + i5 + 2;
                                String str4 = "";
                                String str5 = "";
                                String str6 = "";
                                if (i7 < iMax) {
                                    bArr5[i6] = bArr4[i7];
                                    zArr[i6] = true;
                                    CRC32 crc33 = new CRC32();
                                    crc33.update(bArr5[i6]);
                                    str4 = "SNDQ|3|" + hexString + "_rgb|D|" + i4 + "|" + (i6 * 3) + "|" + i7 + "|" + iMax + "|" + bArr.length + "|" + value + "|" + crc33.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr5[i6], "ISO-8859-1");
                                    if (str4.length() > str3.length()) {
                                        str = str4;
                                        str3 = str4;
                                    } else {
                                        str = str4;
                                    }
                                } else {
                                    str = str4;
                                }
                                if (i8 < iMax) {
                                    bArr6[i6] = bArr4[i8];
                                    zArr2[i6] = true;
                                    CRC32 crc34 = new CRC32();
                                    crc34.update(bArr6[i6]);
                                    str5 = "SNDQ|3|" + hexString + "_rgb|D|" + i4 + "|" + ((i6 * 3) + 1) + "|" + i8 + "|" + iMax + "|" + bArr.length + "|" + value + "|" + crc34.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr6[i6], "ISO-8859-1");
                                    if (str5.length() > str3.length()) {
                                        str2 = str5;
                                        str3 = str5;
                                    } else {
                                        str2 = str5;
                                    }
                                } else {
                                    str2 = str5;
                                }
                                if (i9 < iMax) {
                                    bArr7[i6] = bArr4[i9];
                                    zArr3[i6] = true;
                                    CRC32 crc35 = new CRC32();
                                    crc35.update(bArr7[i6]);
                                    String str7 = "SNDQ|3|" + hexString + "_rgb|D|" + i4 + "|" + ((i6 * 3) + 2) + "|" + i9 + "|" + iMax + "|" + bArr.length + "|" + value + "|" + crc35.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr7[i6], "ISO-8859-1");
                                    if (str7.length() > str3.length()) {
                                        str6 = str7;
                                        str3 = str7;
                                    } else {
                                        str6 = str7;
                                    }
                                }
                                arrayList.add(new String[]{str, str2, str6});
                                arrayList2.add(Integer.valueOf(i4));
                            }
                            byte[] bArr8 = new byte[250];
                            byte[] bArr9 = new byte[250];
                            byte[] bArr10 = new byte[250];
                            for (int i10 = 0; i10 < iMax2; i10++) {
                                if (zArr[i10]) {
                                    for (int i11 = 0; i11 < 250; i11++) {
                                        bArr8[i11] = (byte) (bArr8[i11] ^ bArr5[i10][i11]);
                                    }
                                }
                                if (zArr2[i10]) {
                                    for (int i12 = 0; i12 < 250; i12++) {
                                        bArr9[i12] = (byte) (bArr9[i12] ^ bArr6[i10][i12]);
                                    }
                                }
                                if (zArr3[i10]) {
                                    for (int i13 = 0; i13 < 250; i13++) {
                                        bArr10[i13] = (byte) (bArr10[i13] ^ bArr7[i10][i13]);
                                    }
                                }
                            }
                            CRC32 crc36 = new CRC32();
                            crc36.update(bArr8);
                            CRC32 crc37 = new CRC32();
                            crc37.update(bArr9);
                            CRC32 crc38 = new CRC32();
                            crc38.update(bArr10);
                            String str8 = "SNDQ|3|" + hexString + "_rgb|P|" + i4 + "|12|-1|" + iMax + "|" + bArr.length + "|" + value + "|" + crc36.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr8, "ISO-8859-1");
                            String str9 = "SNDQ|3|" + hexString + "_rgb|P|" + i4 + "|13|-1|" + iMax + "|" + bArr.length + "|" + value + "|" + crc37.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr9, "ISO-8859-1");
                            String str10 = "SNDQ|3|" + hexString + "_rgb|P|" + i4 + "|14|-1|" + iMax + "|" + bArr.length + "|" + value + "|" + crc38.getValue() + "|" + i + "|" + strEncode + "|250:" + new String(bArr10, "ISO-8859-1");
                            if (str8.length() > str3.length()) {
                                str3 = str8;
                            }
                            if (str9.length() > str3.length()) {
                                str3 = str9;
                            }
                            if (str10.length() > str3.length()) {
                                str3 = str10;
                            }
                            arrayList.add(new String[]{str8, str9, str10});
                            arrayList2.add(Integer.valueOf(i4));
                        }
                        EnumMap enumMap = new EnumMap(EncodeHintType.class);
                        enumMap.put(EncodeHintType.CHARACTER_SET, "ISO-8859-1");
                        enumMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
                        enumMap.put(EncodeHintType.MARGIN, 2);
                        int iMax3 = Math.max(1, ((new QRCodeWriter().encode(str3, BarcodeFormat.QR_CODE, 0, 0, enumMap).getWidth() - 4) - 17) / 4);
                        final EnumMap enumMap2 = new EnumMap(EncodeHintType.class);
                        enumMap2.put(EncodeHintType.CHARACTER_SET, "ISO-8859-1");
                        enumMap2.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
                        enumMap2.put(EncodeHintType.MARGIN, 2);
                        enumMap2.put(EncodeHintType.QR_VERSION, Integer.valueOf(iMax3));
                        int size = arrayList.size();
                        final Bitmap[] bitmapArr = new Bitmap[size];
                        QRCodeWriter qRCodeWriter = new QRCodeWriter();
                        String[] strArr = (String[]) arrayList.get(0);
                        bitmapArr[0] = MainActivity.this.renderRgbMatrixToBitmap((strArr[0] == null || strArr[0].isEmpty()) ? null : qRCodeWriter.encode(strArr[0], BarcodeFormat.QR_CODE, 0, 0, enumMap2), (strArr[1] == null || strArr[1].isEmpty()) ? null : qRCodeWriter.encode(strArr[1], BarcodeFormat.QR_CODE, 0, 0, enumMap2), (strArr[2] == null || strArr[2].isEmpty()) ? null : qRCodeWriter.encode(strArr[2], BarcodeFormat.QR_CODE, 0, 0, enumMap2));
                        final int[] iArr = new int[arrayList2.size()];
                        for (int i14 = 0; i14 < arrayList2.size(); i14++) {
                            iArr[i14] = ((Integer) arrayList2.get(i14)).intValue();
                        }
                        MainActivity mainActivity = MainActivity.this;
                        final SoundTile soundTile2 = soundTile;
                        final byte[] bArr11 = audioBytesForTile;
                        mainActivity.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.90.1
                            @Override // java.lang.Runnable
                            public void run() {
                                MainActivity.this.showAnimatedQrPlayer(soundTile2.name, bArr11.length, bitmapArr, iArr, iCeil);
                            }
                        });
                        for (int i15 = 1; i15 < size; i15++) {
                            final int frameIdx = i15;
                            executorServiceNewFixedThreadPool.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.90.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        if (!Thread.currentThread().isInterrupted()) {
                                            QRCodeWriter qRCodeWriter2 = new QRCodeWriter();
                                            String[] strArr2 = (String[]) arrayList.get(frameIdx);
                                            bitmapArr[frameIdx] = MainActivity.this.renderRgbMatrixToBitmap((strArr2[0] == null || strArr2[0].isEmpty()) ? null : qRCodeWriter2.encode(strArr2[0], BarcodeFormat.QR_CODE, 0, 0, enumMap2), (strArr2[1] == null || strArr2[1].isEmpty()) ? null : qRCodeWriter2.encode(strArr2[1], BarcodeFormat.QR_CODE, 0, 0, enumMap2), (strArr2[2] == null || strArr2[2].isEmpty()) ? null : qRCodeWriter2.encode(strArr2[2], BarcodeFormat.QR_CODE, 0, 0, enumMap2));
                                        }
                                    } catch (Throwable th3) {
                                        th3.printStackTrace();
                                    }
                                }
                            });
                        }
                    } catch (Throwable th3) {
                        th3.printStackTrace();
                        MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.90.3
                            @Override // java.lang.Runnable
                            public void run() {
                            }
                        });
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAnimatedQrPlayer(String str, int i, Bitmap[] bitmapArr, int[] iArr, int i2) {
        this.senderFrameBlockMap = iArr;
        this.senderTotalBlocks = i2;
        this.senderBlockAcked = new boolean[i2];
        this.senderActiveFrameIndices = Collections.synchronizedList(new ArrayList());
        for (int i3 = 0; i3 < bitmapArr.length; i3++) {
            this.senderActiveFrameIndices.add(Integer.valueOf(i3));
        }
        this.qrRgbBitmaps = bitmapArr;
        this.qrBitmaps = this.qrRgbBitmaps;
        this.qrIsRgbMode = true;
        this.qrCurrentFrame = 0;
        this.qrLoopCount = 1;
        this.qrIsPaused = false;
        this.qrIntervalMs = 133;
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_animated_qr, (ViewGroup) null);
        ((TextView) viewInflate.findViewById(R.id.dialog_qr_tv_sound_name)).setText("Broadcasting: [" + str + "] (" + (i / AcousticBackchannel.WINDOW_SIZE) + " KB)");
        final TextView textView = (TextView) viewInflate.findViewById(R.id.dialog_qr_tv_frame_info);
        final TextView textView2 = (TextView) viewInflate.findViewById(R.id.dialog_qr_tv_speed);
        final ImageView imageView = (ImageView) viewInflate.findViewById(R.id.dialog_qr_iv_display);
        final SeekBar seekBar = (SeekBar) viewInflate.findViewById(R.id.dialog_qr_seek_speed);
        final Button button = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_pause);
        final Button button2 = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_speed_100);
        final Button button3 = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_speed_133);
        final Button button4 = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_speed_150);
        final Button button5 = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_speed_200);
        final Button button6 = (Button) viewInflate.findViewById(R.id.dialog_qr_btn_speed_350);
        final Runnable runnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.91
            @Override // java.lang.Runnable
            public void run() {
                int i4 = R.drawable.btn_preset_active;
                if (button2 != null) {
                    button2.setBackgroundResource(MainActivity.this.qrIntervalMs == 100 ? R.drawable.btn_preset_active : R.drawable.btn_preset_bg);
                }
                if (button3 != null) {
                    button3.setBackgroundResource(MainActivity.this.qrIntervalMs == 133 ? R.drawable.btn_preset_active : R.drawable.btn_preset_bg);
                }
                if (button4 != null) {
                    button4.setBackgroundResource(MainActivity.this.qrIntervalMs == 150 ? R.drawable.btn_preset_active : R.drawable.btn_preset_bg);
                }
                if (button5 != null) {
                    button5.setBackgroundResource(MainActivity.this.qrIntervalMs == 200 ? R.drawable.btn_preset_active : R.drawable.btn_preset_bg);
                }
                if (button6 != null) {
                    Button button7 = button6;
                    if (MainActivity.this.qrIntervalMs != 350) {
                        i4 = R.drawable.btn_preset_bg;
                    }
                    button7.setBackgroundResource(i4);
                }
            }
        };
        runnable.run();
        updateSpeedDisplay(textView2, this.qrIntervalMs);
        seekBar.setProgress(this.qrIntervalMs - 50);
        int iMin = Math.min(((int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.95d)) - ((int) TypedValue.applyDimension(1, 32.0f, getResources().getDisplayMetrics())), (int) (((double) getResources().getDisplayMetrics().heightPixels) * 0.44d));
        View viewFindViewById = viewInflate.findViewById(R.id.dialog_qr_frame_box);
        if (viewFindViewById != null) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iMin, iMin);
            layoutParams.gravity = 1;
            layoutParams.topMargin = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
            viewFindViewById.setLayoutParams(layoutParams);
        }
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -1);
        layoutParams2.gravity = 17;
        imageView.setLayoutParams(layoutParams2);
        if (this.qrBitmaps != null && this.qrBitmaps.length > 0 && this.qrBitmaps[0] != null) {
            imageView.setImageBitmap(this.qrBitmaps[0]);
        }
        updateChannelRotationFilter(imageView, this.qrLoopCount);
        this.senderTvFrameInfo = textView;
        textView.setText("Frame 1 of " + this.qrBitmaps.length + " • ⚡ RGB 3x • Loop #1 [RGB] • 🎙️ Acoustic ACK Active");
        if (checkSelfPermission("android.permission.RECORD_AUDIO") == 0) {
            startAcousticAckListener();
        } else {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, REQ_PERM_RECORD_AUDIO);
        }
        this.qrAnimHandler = new Handler(Looper.getMainLooper());
        this.qrAnimRunnable = new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.92
            @Override // java.lang.Runnable
            public void run() {
                int size;
                int iIntValue;
                String str2;
                String str3;
                if (!MainActivity.this.qrIsPaused && MainActivity.this.qrBitmaps != null && MainActivity.this.qrBitmaps.length > 0) {
                    synchronized (MainActivity.this.senderActiveFrameIndices) {
                        size = MainActivity.this.senderActiveFrameIndices.size();
                        if (size > 0) {
                            MainActivity.this.qrCurrentFrame = (MainActivity.this.qrCurrentFrame + 1) % size;
                            iIntValue = ((Integer) MainActivity.this.senderActiveFrameIndices.get(MainActivity.this.qrCurrentFrame)).intValue();
                        } else {
                            MainActivity.this.qrCurrentFrame = (MainActivity.this.qrCurrentFrame + 1) % MainActivity.this.qrBitmaps.length;
                            iIntValue = MainActivity.this.qrCurrentFrame;
                        }
                    }
                    if (iIntValue >= 0 && iIntValue < MainActivity.this.qrBitmaps.length && MainActivity.this.qrBitmaps[iIntValue] != null) {
                        if (MainActivity.this.qrCurrentFrame == 0) {
                            MainActivity.this.qrLoopCount++;
                            MainActivity.this.updateChannelRotationFilter(imageView, MainActivity.this.qrLoopCount);
                        }
                        imageView.setImageBitmap(MainActivity.this.qrBitmaps[iIntValue]);
                        if (MainActivity.this.qrLoopCount % 3 == 1) {
                            str2 = " [RGB]";
                        } else {
                            str2 = MainActivity.this.qrLoopCount % 3 == 2 ? " [BRG ↺1]" : " [GBR ↺2]";
                        }
                        if (size < MainActivity.this.qrBitmaps.length && size > 0) {
                            str3 = " • 🎙️ Focus: " + size + "/" + MainActivity.this.qrBitmaps.length + " frames";
                        } else {
                            str3 = " • 🎙️ Acoustic ACK Active";
                        }
                        TextView textView3 = textView;
                        StringBuilder sbAppend = new StringBuilder("Frame ").append(MainActivity.this.qrCurrentFrame + 1).append(" of ");
                        if (size <= 0) {
                            size = MainActivity.this.qrBitmaps.length;
                        }
                        textView3.setText(sbAppend.append(size).append(" • ⚡ RGB 3x • Loop #").append(MainActivity.this.qrLoopCount).append(str2).append(str3).toString());
                    }
                }
                if (MainActivity.this.qrAnimHandler != null) {
                    MainActivity.this.qrAnimHandler.postDelayed(this, MainActivity.this.qrIntervalMs);
                }
            }
        };
        this.qrAnimHandler.postDelayed(this.qrAnimRunnable, this.qrIntervalMs);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.nopeprosonly.opensound.MainActivity.93
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i4, boolean z) {
                if (z) {
                    MainActivity.this.qrIntervalMs = i4 + 50;
                    MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                    runnable.run();
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_speed_100).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.94
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIntervalMs = 100;
                seekBar.setProgress(50);
                MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                runnable.run();
            }
        });
        if (button3 != null) {
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.95
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.qrIntervalMs = 133;
                    seekBar.setProgress(83);
                    MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                    runnable.run();
                }
            });
        }
        viewInflate.findViewById(R.id.dialog_qr_btn_speed_150).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.96
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIntervalMs = 150;
                seekBar.setProgress(100);
                MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                runnable.run();
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_speed_200).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.97
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIntervalMs = 200;
                seekBar.setProgress(150);
                MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                runnable.run();
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_speed_350).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.98
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIntervalMs = 350;
                seekBar.setProgress(300);
                MainActivity.this.updateSpeedDisplay(textView2, MainActivity.this.qrIntervalMs);
                runnable.run();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.99
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIsPaused = !MainActivity.this.qrIsPaused;
                button.setText(MainActivity.this.qrIsPaused ? "▶ Resume" : "⏸ Pause");
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_prev).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.100
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIsPaused = true;
                button.setText("▶ Resume");
                if (MainActivity.this.qrBitmaps != null && MainActivity.this.qrBitmaps.length > 0) {
                    int length = ((MainActivity.this.qrCurrentFrame - 1) + MainActivity.this.qrBitmaps.length) % MainActivity.this.qrBitmaps.length;
                    if (MainActivity.this.qrBitmaps[length] != null) {
                        MainActivity.this.qrCurrentFrame = length;
                        imageView.setImageBitmap(MainActivity.this.qrBitmaps[MainActivity.this.qrCurrentFrame]);
                        textView.setText("Frame " + (MainActivity.this.qrCurrentFrame + 1) + " of " + MainActivity.this.qrBitmaps.length + " (Paused)");
                    }
                }
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_next).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.101
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.qrIsPaused = true;
                button.setText("▶ Resume");
                if (MainActivity.this.qrBitmaps != null && MainActivity.this.qrBitmaps.length > 0) {
                    int length = (MainActivity.this.qrCurrentFrame + 1) % MainActivity.this.qrBitmaps.length;
                    if (MainActivity.this.qrBitmaps[length] != null) {
                        MainActivity.this.qrCurrentFrame = length;
                        imageView.setImageBitmap(MainActivity.this.qrBitmaps[MainActivity.this.qrCurrentFrame]);
                        textView.setText("Frame " + (MainActivity.this.qrCurrentFrame + 1) + " of " + MainActivity.this.qrBitmaps.length + " (Paused)");
                    }
                }
            }
        });
        viewInflate.findViewById(R.id.dialog_qr_btn_close).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.102
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.qrSenderDialog != null) {
                    MainActivity.this.qrSenderDialog.dismiss();
                }
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(viewInflate);
        this.qrSenderDialog = builder.create();
        this.qrSenderDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.nopeprosonly.opensound.MainActivity.103
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                if (MainActivity.this.qrAnimHandler != null) {
                    MainActivity.this.qrAnimHandler.removeCallbacksAndMessages(null);
                    MainActivity.this.qrAnimHandler = null;
                }
                if (MainActivity.this.acousticReceiver != null) {
                    MainActivity.this.acousticReceiver.stop();
                    MainActivity.this.acousticReceiver = null;
                }
                if (MainActivity.this.qrEncodePool != null) {
                    try {
                        MainActivity.this.qrEncodePool.shutdownNow();
                    } catch (Throwable th) {
                    }
                    MainActivity.this.qrEncodePool = null;
                }
                MainActivity.this.qrBitmaps = null;
                MainActivity.this.qrBwBitmaps = null;
                MainActivity.this.qrRgbBitmaps = null;
            }
        });
        this.qrSenderDialog.show();
        if (this.qrSenderDialog.getWindow() != null) {
            this.qrSenderDialog.getWindow().setLayout((int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.95d), -2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSpeedDisplay(TextView textView, int i) {
        textView.setText(String.format("Frame Switch Speed: %d ms (%.1f FPS)", Integer.valueOf(i), Double.valueOf(1000.0d / ((double) i))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkCameraAndOpenScanner() {
        if (checkSelfPermission("android.permission.CAMERA") != 0) {
            requestPermissions(new String[]{"android.permission.CAMERA"}, REQ_PERM_CAMERA);
        } else {
            openOpticalQrScanner();
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == REQ_PERM_CAMERA) {
            if (iArr.length > 0 && iArr[0] == 0) {
                openOpticalQrScanner();
                return;
            }
            return;
        }
        if (i == REQ_PERM_RECORD_AUDIO && iArr.length > 0 && iArr[0] == 0) {
            AppLog.i("ACOUSTIC", "RECORD_AUDIO permission granted by user. Activating acoustic listener!");
            if (this.senderActiveFrameIndices != null && this.qrSenderDialog != null && this.qrSenderDialog.isShowing()) {
                startAcousticAckListener();
            }
        }
    }

    private void openOpticalQrScanner() {
        this.rxFileId = null;
        this.rxFileName = null;
        this.rxTotalChunks = 0;
        this.rxTotalBytes = 0;
        this.rxGlobalCrc = 0L;
        this.rxChunks = null;
        this.rxParity = null;
        this.rxFecRecoveredCount = 0;
        this.rxReceivedCount = 0;
        this.rxLoopNum = 1;
        this.rxHighestSeqSeen = 0;
        this.hasDecodedBefore = false;
        this.lastDecodeTime = 0L;
        Arrays.fill(this.lastDecodedLumaSamples, 0);
        if (this.rxAcousticTransmitter != null) {
            this.rxAcousticTransmitter.release();
        }
        this.rxAcousticTransmitter = new AcousticBackchannel.Transmitter();
        try {
            AudioManager audioManager = (AudioManager) getSystemService("audio");
            if (audioManager != null) {
                int streamVolume = audioManager.getStreamVolume(3);
                int streamMaxVolume = audioManager.getStreamMaxVolume(3);
                if (streamVolume < ((int) (streamMaxVolume * 0.7f))) {
                    audioManager.setStreamVolume(3, (int) (streamMaxVolume * 0.85f), 0);
                    AppLog.i("ACOUSTIC", "Adjusted media volume for acoustic ACKs: " + ((int) (streamMaxVolume * 0.85f)) + "/" + streamMaxVolume);
                }
            }
        } catch (Throwable th) {
        }
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_qr_scanner, (ViewGroup) null);
        this.rxFirstFrameTimeMs = 0L;
        this.rxLastFrameTimeMs = 0L;
        this.rxFrameCount = 0;
        this.rxIsFinished = false;
        AppLog.i("QR_SCANNER", "Optical QR Scanner camera started. Waiting for incoming stream...");
        this.scannerFrameContainer = (FrameLayout) viewInflate.findViewById(R.id.scanner_frame_container);
        this.scannerSurfaceView = (SurfaceView) viewInflate.findViewById(R.id.scanner_surface_view);
        this.scannerFocusRing = (ImageView) viewInflate.findViewById(R.id.scanner_focus_ring);
        this.scannerBtnSwitchCam = (Button) viewInflate.findViewById(R.id.scanner_btn_switch_cam);
        this.scannerBtnZoom = (Button) viewInflate.findViewById(R.id.scanner_btn_zoom);
        this.scannerProgressBar = (ProgressBar) viewInflate.findViewById(R.id.scanner_progress_bar);
        this.scannerTvStatus = (TextView) viewInflate.findViewById(R.id.scanner_tv_status);
        this.scannerTvSoundName = (TextView) viewInflate.findViewById(R.id.scanner_tv_sound_name);
        this.scannerTvProgressText = (TextView) viewInflate.findViewById(R.id.scanner_tv_progress_text);
        this.scannerTvLoops = (TextView) viewInflate.findViewById(R.id.scanner_tv_loops);
        this.scannerTvMissingHint = (TextView) viewInflate.findViewById(R.id.scanner_tv_missing_hint);
        this.scannerLayoutChips = (LinearLayout) viewInflate.findViewById(R.id.scanner_layout_frame_chips);
        this.scannerFrameContainer.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.MainActivity.104
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() != 0) {
                    return false;
                }
                MainActivity.this.triggerTouchToFocus(motionEvent.getX(), motionEvent.getY(), view.getWidth(), view.getHeight());
                return true;
            }
        });
        this.scannerBtnSwitchCam.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.105
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int numberOfCameras = Camera.getNumberOfCameras();
                if (numberOfCameras > 1) {
                    MainActivity.this.currentCameraId = (MainActivity.this.currentCameraId + 1) % numberOfCameras;
                    MainActivity.this.scannerBtnSwitchCam.setText("🔄 Cam " + (MainActivity.this.currentCameraId + 1) + "/" + numberOfCameras);
                    MainActivity.this.stopCamera();
                    if (MainActivity.this.scannerSurfaceHolder == null) {
                        return;
                    }
                    MainActivity.this.startCamera(MainActivity.this.scannerSurfaceHolder);
                }
            }
        });
        this.scannerBtnZoom.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.106
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.scannerCamera != null && MainActivity.this.zoomLevels != null && MainActivity.this.zoomLevels.length > 0) {
                    try {
                        Camera.Parameters parameters = MainActivity.this.scannerCamera.getParameters();
                        MainActivity.this.currentZoomIndex = (MainActivity.this.currentZoomIndex + 1) % MainActivity.this.zoomLevels.length;
                        parameters.setZoom(MainActivity.this.zoomLevels[MainActivity.this.currentZoomIndex]);
                        MainActivity.this.scannerCamera.setParameters(parameters);
                        MainActivity.this.scannerBtnZoom.setText("🔍 " + MainActivity.this.zoomLabels[MainActivity.this.currentZoomIndex]);
                    } catch (Throwable th2) {
                        th2.printStackTrace();
                    }
                }
            }
        });
        this.scannerExecutor = Executors.newSingleThreadExecutor();
        this.channelExecutor = Executors.newFixedThreadPool(3);
        this.scannerSurfaceHolder = this.scannerSurfaceView.getHolder();
        this.scannerSurfaceHolder.addCallback(new SurfaceHolder.Callback() { // from class: com.nopeprosonly.opensound.MainActivity.107
            @Override // android.view.SurfaceHolder.Callback
            public void surfaceCreated(SurfaceHolder surfaceHolder) {
                MainActivity.this.startCamera(surfaceHolder);
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
            }

            @Override // android.view.SurfaceHolder.Callback
            public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
                MainActivity.this.stopCamera();
            }
        });
        viewInflate.findViewById(R.id.scanner_btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.MainActivity.108
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.qrScannerDialog != null) {
                    MainActivity.this.qrScannerDialog.dismiss();
                }
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(viewInflate);
        this.qrScannerDialog = builder.create();
        this.qrScannerDialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.nopeprosonly.opensound.MainActivity.109
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialogInterface) {
                if (!MainActivity.this.rxIsFinished) {
                    if (MainActivity.this.rxFirstFrameTimeMs > 0) {
                        long jCurrentTimeMillis = System.currentTimeMillis() - MainActivity.this.rxFirstFrameTimeMs;
                        AppLog.w("QR_SCANNER", "=======================================================");
                        AppLog.w("QR_SCANNER", "OPTICAL SCANNER CANCELLED / DISMISSED!");
                        AppLog.w("QR_SCANNER", "Time from FIRST FRAME to CANCEL: " + jCurrentTimeMillis + " ms (" + String.format(Locale.US, "%.3f", Double.valueOf(jCurrentTimeMillis / 1000.0d)) + " seconds)");
                        AppLog.w("QR_SCANNER", "Chunks recovered before cancel: " + MainActivity.this.rxReceivedCount + " / " + MainActivity.this.rxTotalChunks + " | Total incoming frames seen: " + MainActivity.this.rxFrameCount);
                        AppLog.w("QR_SCANNER", "=======================================================");
                    } else {
                        AppLog.i("QR_SCANNER", "Optical QR Scanner closed before detecting any frames.");
                    }
                }
                if (MainActivity.this.rxAcousticTransmitter != null) {
                    MainActivity.this.rxAcousticTransmitter.release();
                    MainActivity.this.rxAcousticTransmitter = null;
                }
                MainActivity.this.stopCamera();
                if (MainActivity.this.scannerExecutor != null) {
                    MainActivity.this.scannerExecutor.shutdown();
                    MainActivity.this.scannerExecutor = null;
                }
                if (MainActivity.this.channelExecutor != null) {
                    MainActivity.this.channelExecutor.shutdownNow();
                    MainActivity.this.channelExecutor = null;
                }
            }
        });
        this.qrScannerDialog.show();
        if (this.qrScannerDialog.getWindow() != null) {
            this.qrScannerDialog.getWindow().setLayout((int) (((double) getResources().getDisplayMetrics().widthPixels) * 0.95d), -2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCamera(SurfaceHolder surfaceHolder) {
        Camera.Size size;
        int[] next;
        int iAbs;
        try {
            int numberOfCameras = Camera.getNumberOfCameras();
            if (numberOfCameras > 1) {
                this.scannerBtnSwitchCam.setVisibility(0);
                this.scannerBtnSwitchCam.setText("🔄 Cam " + (this.currentCameraId + 1) + "/" + numberOfCameras);
            } else {
                this.scannerBtnSwitchCam.setVisibility(8);
            }
            this.scannerCamera = Camera.open(this.currentCameraId);
            this.scannerCamera.setDisplayOrientation(90);
            this.scannerCamera.setPreviewDisplay(surfaceHolder);
            Camera.Parameters parameters = this.scannerCamera.getParameters();
            List<Camera.Size> supportedPreviewSizes = parameters.getSupportedPreviewSizes();
            int i = Integer.MAX_VALUE;
            if (supportedPreviewSizes == null) {
                size = null;
            } else {
                Camera.Size size2 = null;
                for (Camera.Size size3 : supportedPreviewSizes) {
                    if (size3.width <= 1280 && size3.height <= 720 && size3.width >= 640 && size3.height >= 480 && (iAbs = Math.abs((size3.width * size3.height) - 921600)) < i) {
                        i = iAbs;
                        size2 = size3;
                    }
                }
                if (size2 == null) {
                    for (Camera.Size size4 : supportedPreviewSizes) {
                        if (size4.width >= 640 && size4.height >= 480 && (size2 == null || size4.width * size4.height < size2.width * size2.height)) {
                            size2 = size4;
                        }
                    }
                }
                Camera.Size size5 = size2;
                size = (size5 != null || supportedPreviewSizes.isEmpty()) ? size5 : supportedPreviewSizes.get(0);
            }
            if (size != null) {
                this.previewWidth = size.width;
                this.previewHeight = size.height;
                parameters.setPreviewSize(this.previewWidth, this.previewHeight);
                Log.d("SoundboardScanner", "Using preview size: " + this.previewWidth + "x" + this.previewHeight);
            }
            List<String> supportedFocusModes = parameters.getSupportedFocusModes();
            if (supportedFocusModes != null && supportedFocusModes.contains("continuous-picture")) {
                parameters.setFocusMode("continuous-picture");
            } else if (supportedFocusModes != null && supportedFocusModes.contains("auto")) {
                parameters.setFocusMode("auto");
            }
            if (parameters.isZoomSupported()) {
                int maxZoom = parameters.getMaxZoom();
                List<Integer> zoomRatios = parameters.getZoomRatios();
                ArrayList arrayList = new ArrayList();
                ArrayList arrayList2 = new ArrayList();
                arrayList.add(0);
                arrayList2.add("1.0x");
                if (zoomRatios != null && zoomRatios.size() > 1) {
                    int iFindClosestRatioIndex = findClosestRatioIndex(zoomRatios, 200);
                    if (iFindClosestRatioIndex > 0 && !arrayList.contains(Integer.valueOf(iFindClosestRatioIndex))) {
                        arrayList.add(Integer.valueOf(iFindClosestRatioIndex));
                        arrayList2.add(String.format(Locale.US, "%.1fx", Double.valueOf(((double) zoomRatios.get(iFindClosestRatioIndex).intValue()) / 100.0d)));
                    }
                    int iFindClosestRatioIndex2 = findClosestRatioIndex(zoomRatios, 300);
                    if (iFindClosestRatioIndex2 > 0 && !arrayList.contains(Integer.valueOf(iFindClosestRatioIndex2))) {
                        arrayList.add(Integer.valueOf(iFindClosestRatioIndex2));
                        arrayList2.add(String.format(Locale.US, "%.1fx", Double.valueOf(((double) zoomRatios.get(iFindClosestRatioIndex2).intValue()) / 100.0d)));
                    }
                }
                if (arrayList.size() == 1 && maxZoom > 0) {
                    arrayList.add(Integer.valueOf(maxZoom / 2));
                    arrayList2.add("2.0x");
                    arrayList.add(Integer.valueOf(maxZoom));
                    arrayList2.add("Max");
                }
                this.zoomLevels = new int[arrayList.size()];
                this.zoomLabels = new String[arrayList.size()];
                for (int i2 = 0; i2 < arrayList.size(); i2++) {
                    this.zoomLevels[i2] = ((Integer) arrayList.get(i2)).intValue();
                    this.zoomLabels[i2] = (String) arrayList2.get(i2);
                }
                int i3 = 0;
                while (true) {
                    if (i3 >= arrayList.size()) {
                        i3 = 0;
                        break;
                    } else if (this.zoomLabels[i3].contains("2.") || this.zoomLabels[i3].contains("2x")) {
                        break;
                    } else {
                        i3++;
                    }
                }
                if (i3 == 0 && arrayList.size() > 1) {
                    i3 = 1;
                }
                this.currentZoomIndex = i3;
                parameters.setZoom(this.zoomLevels[this.currentZoomIndex]);
                this.scannerBtnZoom.setVisibility(0);
                this.scannerBtnZoom.setText("🔍 " + this.zoomLabels[this.currentZoomIndex]);
            } else {
                this.scannerBtnZoom.setVisibility(8);
            }
            List<int[]> supportedPreviewFpsRange = parameters.getSupportedPreviewFpsRange();
            if (supportedPreviewFpsRange != null && !supportedPreviewFpsRange.isEmpty()) {
                int[] iArr = null;
                Iterator<int[]> it = supportedPreviewFpsRange.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        next = iArr;
                        break;
                    }
                    next = it.next();
                    if (next[0] == 30000 && next[1] == 30000) {
                        break;
                    }
                    if (iArr == null || next[1] > iArr[1] || (next[1] == iArr[1] && next[0] > iArr[0])) {
                        iArr = next;
                    }
                }
                if (next != null) {
                    parameters.setPreviewFpsRange(next[0], next[1]);
                    Log.d("SoundboardScanner", "LOCKED PREVIEW FPS RANGE: [" + next[0] + ", " + next[1] + "]");
                    AppLog.i("QR_SCANNER", "Locked Preview FPS: [" + next[0] + ", " + next[1] + "]");
                }
            }
            try {
                int minExposureCompensation = parameters.getMinExposureCompensation();
                int maxExposureCompensation = parameters.getMaxExposureCompensation();
                float exposureCompensationStep = parameters.getExposureCompensationStep();
                if (exposureCompensationStep > 0.0f && minExposureCompensation < 0) {
                    int iMax = Math.max(minExposureCompensation, Math.min(0, Math.round((-1.2f) / exposureCompensationStep)));
                    parameters.setExposureCompensation(iMax);
                    Log.d("SoundboardScanner", "Negative exposure set: " + iMax + " (" + (iMax * exposureCompensationStep) + " EV)");
                    AppLog.i("QR_SCANNER", "Camera Exposure Compensation set to " + (iMax * exposureCompensationStep) + " EV (step=" + exposureCompensationStep + ", idx=" + iMax + ", range [" + minExposureCompensation + ".." + maxExposureCompensation + "])");
                }
            } catch (Throwable th) {
                Log.w("SoundboardScanner", "Exposure compensation not supported: " + th.getMessage());
            }
            parameters.setPreviewFormat(17);
            this.scannerCamera.setParameters(parameters);
            Log.d("SoundboardScanner", "CAMERA PREVIEW FORMAT: " + this.scannerCamera.getParameters().getPreviewFormat() + ", size=" + this.previewWidth + "x" + this.previewHeight);
            if (size != null) {
                final double d = ((double) size.height) / ((double) size.width);
                this.scannerFrameContainer.post(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.110
                    @Override // java.lang.Runnable
                    public void run() {
                        int width = MainActivity.this.scannerFrameContainer.getWidth();
                        if (width > 0) {
                            int i4 = (int) (((double) width) / d);
                            int iMin = Math.min(i4, (int) TypedValue.applyDimension(1, 360.0f, MainActivity.this.getResources().getDisplayMetrics()));
                            ViewGroup.LayoutParams layoutParams = MainActivity.this.scannerFrameContainer.getLayoutParams();
                            layoutParams.height = iMin;
                            MainActivity.this.scannerFrameContainer.setLayoutParams(layoutParams);
                            MainActivity.this.scannerSurfaceView.setLayoutParams(new FrameLayout.LayoutParams(width, i4, 17));
                        }
                    }
                });
            }
            int i4 = ((this.previewWidth * this.previewHeight) * 3) / 2;
            for (int i5 = 0; i5 < 3; i5++) {
                this.scannerCamera.addCallbackBuffer(new byte[i4]);
            }
            this.scannerCamera.setPreviewCallbackWithBuffer(new AnonymousClass111());
            this.scannerCamera.startPreview();
        } catch (Throwable th2) {
            th2.printStackTrace();
        }
    }

    /* JADX INFO: renamed from: com.nopeprosonly.opensound.MainActivity$111, reason: invalid class name */
    class AnonymousClass111 implements Camera.PreviewCallback {
        AnonymousClass111() {
        }

        @Override // android.hardware.Camera.PreviewCallback
        public void onPreviewFrame(byte[] bArr, Camera camera) {
            if (bArr != null && MainActivity.this.previewWidth > 0 && MainActivity.this.previewHeight > 0) {
                int i = MainActivity.this.previewWidth;
                int i2 = MainActivity.this.previewHeight;
                int i3 = (int) (((double) i) * 0.6d);
                if ((i3 & 1) != 0) {
                    i3--;
                }
                int i4 = (int) (((double) i2) * 0.6d);
                int i5 = (i - i3) / 2;
                if ((i5 & 1) != 0) {
                    i5--;
                }
                int i6 = (i2 - i4) / 2;
                int i7 = i3 / 8;
                int i8 = i4 / 8;
                int[] iArr = new int[64];
                int i9 = 0;
                int i10 = 0;
                while (true) {
                    int i11 = i10;
                    if (i11 >= 8) {
                        break;
                    }
                    int i12 = (((i11 * i8) + i6) * i) + i5;
                    int i13 = 0;
                    while (i13 < 8) {
                        iArr[i9] = bArr[(i13 * i7) + i12] & 255;
                        i13++;
                        i9++;
                    }
                    i10 = i11 + 1;
                }
                if (MainActivity.this.hasDecodedBefore && System.currentTimeMillis() - MainActivity.this.lastDecodeTime < 120) {
                    int iAbs = 0;
                    for (int i14 = 0; i14 < 64; i14++) {
                        iAbs += Math.abs(iArr[i14] - MainActivity.this.lastDecodedLumaSamples[i14]);
                    }
                    if (iAbs < 800) {
                        if (camera != null) {
                            try {
                                camera.addCallbackBuffer(bArr);
                                return;
                            } catch (Throwable th) {
                                return;
                            }
                        }
                        return;
                    }
                }
                if (MainActivity.this.isDecodingFrame.compareAndSet(false, true)) {
                    if (MainActivity.this.scannerExecutor != null && !MainActivity.this.scannerExecutor.isShutdown()) {
                        MainActivity.this.scannerExecutor.execute(new AnonymousClass1(bArr, i3, i4, i, i2, i6, i5, iArr));
                        return;
                    }
                    if (camera != null) {
                        try {
                            camera.addCallbackBuffer(bArr);
                        } catch (Throwable th2) {
                        }
                    }
                    MainActivity.this.isDecodingFrame.set(false);
                    return;
                }
                if (camera != null) {
                    try {
                        camera.addCallbackBuffer(bArr);
                        return;
                    } catch (Throwable th3) {
                        return;
                    }
                }
                return;
            }
            if (camera != null && bArr != null) {
                try {
                    camera.addCallbackBuffer(bArr);
                } catch (Throwable th4) {
                }
            }
        }

        /* JADX INFO: renamed from: com.nopeprosonly.opensound.MainActivity$111$1, reason: invalid class name */
        class AnonymousClass1 implements Runnable {
            private final /* synthetic */ int val$cropH;
            private final /* synthetic */ int val$cropL;
            private final /* synthetic */ int val$cropT;
            private final /* synthetic */ int val$cropW;
            private final /* synthetic */ int[] val$currentFrameSamples;
            private final /* synthetic */ byte[] val$data;
            private final /* synthetic */ int val$h;
            private final /* synthetic */ int val$w;

            AnonymousClass1(byte[] bArr, int i, int i2, int i3, int i4, int i5, int i6, int[] iArr) {
                this.val$data = bArr;
                this.val$cropW = i;
                this.val$cropH = i2;
                this.val$w = i3;
                this.val$h = i4;
                this.val$cropT = i5;
                this.val$cropL = i6;
                this.val$currentFrameSamples = iArr;
            }

            @Override // java.lang.Runnable
            public void run() {
                Result resultDecode;
                try {
                    int i = this.val$cropW / 8;
                    int i2 = this.val$cropH / 8;
                    int i3 = 0;
                    int i4 = 0;
                    int i5 = this.val$w * this.val$h;
                    for (int i6 = 0; i6 < 8; i6++) {
                        int i7 = i5 + (((this.val$cropT + (i6 * i2)) >> 1) * this.val$w);
                        int i8 = 0;
                        while (i8 < 8) {
                            int i9 = (((this.val$cropL + (i8 * i)) >> 1) << 1) + i7;
                            int iAbs = Math.abs((this.val$data[i9 + 1] & 255) - 128) + Math.abs((this.val$data[i9] & 255) - 128);
                            i3 += iAbs;
                            if (iAbs <= i4) {
                                iAbs = i4;
                            }
                            i8++;
                            i4 = iAbs;
                        }
                    }
                    boolean z = i3 / 64 > 8 || i4 > 25;
                    QRCodeReader qRCodeReader = new QRCodeReader();
                    if (!z) {
                        try {
                            resultDecode = qRCodeReader.decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(this.val$data, this.val$w, this.val$h, this.val$cropL, this.val$cropT, this.val$cropW, this.val$cropH, false))), MainActivity.this.scannerHints);
                        } catch (ReaderException e) {
                            try {
                                resultDecode = qRCodeReader.decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(this.val$data, this.val$w, this.val$h, 0, 0, this.val$w, this.val$h, false))), MainActivity.this.scannerHints);
                            } catch (ReaderException e2) {
                                resultDecode = null;
                            }
                        }
                        if (resultDecode != null && resultDecode.getText() != null) {
                            MainActivity.this.lastDecodeTime = System.currentTimeMillis();
                            System.arraycopy(this.val$currentFrameSamples, 0, MainActivity.this.lastDecodedLumaSamples, 0, 64);
                            MainActivity.this.hasDecodedBefore = true;
                            final String text = resultDecode.getText();
                            Log.d("SoundboardScanner", "Decoded QR Frame: " + text.substring(0, Math.min(35, text.length())));
                            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.4
                                @Override // java.lang.Runnable
                                public void run() {
                                    MainActivity.this.handleDecodedQrText(text);
                                }
                            });
                        }
                    } else {
                        int i10 = this.val$cropW * this.val$cropH;
                        if (MainActivity.this.rCropPlane == null || MainActivity.this.rCropPlane.length < i10) {
                            MainActivity.this.rCropPlane = new byte[i10];
                            MainActivity.this.gCropPlane = new byte[i10];
                            MainActivity.this.bCropPlane = new byte[i10];
                        }
                        int iMin = 1382;
                        if (i4 > 0 && i4 < 70) {
                            iMin = Math.min(2250, 103650 / Math.max(30, i4));
                        }
                        int i11 = (iMin * 1436) >> 10;
                        int i12 = (iMin * 352) >> 10;
                        int i13 = (iMin * 731) >> 10;
                        int i14 = (iMin * 1815) >> 10;
                        for (int i15 = 0; i15 < this.val$cropH; i15++) {
                            int i16 = this.val$cropT + i15;
                            int i17 = (this.val$w * i16) + this.val$cropL;
                            int i18 = i5 + ((i16 >> 1) * this.val$w);
                            int i19 = i15 * this.val$cropW;
                            for (int i20 = 0; i20 < this.val$cropW; i20 += 2) {
                                int i21 = this.val$cropL + i20 + i18;
                                int i22 = (this.val$data[i21] & 255) - 128;
                                int i23 = (this.val$data[i21 + 1] & 255) - 128;
                                int i24 = (i11 * i22) >> 10;
                                int i25 = ((i22 * i13) + (i12 * i23)) >> 10;
                                int i26 = (i23 * i14) >> 10;
                                int i27 = this.val$data[i17 + i20] & 255;
                                int i28 = i27 + i24;
                                int i29 = i27 - i25;
                                int i30 = i27 + i26;
                                int i31 = i19 + i20;
                                byte[] bArr = MainActivity.this.rCropPlane;
                                if (i28 < 0) {
                                    i28 = 0;
                                } else if (i28 > 255) {
                                    i28 = 255;
                                }
                                bArr[i31] = (byte) i28;
                                byte[] bArr2 = MainActivity.this.gCropPlane;
                                if (i29 < 0) {
                                    i29 = 0;
                                } else if (i29 > 255) {
                                    i29 = 255;
                                }
                                bArr2[i31] = (byte) i29;
                                byte[] bArr3 = MainActivity.this.bCropPlane;
                                if (i30 < 0) {
                                    i30 = 0;
                                } else if (i30 > 255) {
                                    i30 = 255;
                                }
                                bArr3[i31] = (byte) i30;
                                int i32 = this.val$data[i17 + i20 + 1] & 255;
                                int i33 = i32 + i24;
                                int i34 = i32 - i25;
                                int i35 = i32 + i26;
                                byte[] bArr4 = MainActivity.this.rCropPlane;
                                int i36 = i31 + 1;
                                if (i33 < 0) {
                                    i33 = 0;
                                } else if (i33 > 255) {
                                    i33 = 255;
                                }
                                bArr4[i36] = (byte) i33;
                                byte[] bArr5 = MainActivity.this.gCropPlane;
                                int i37 = i31 + 1;
                                if (i34 < 0) {
                                    i34 = 0;
                                } else if (i34 > 255) {
                                    i34 = 255;
                                }
                                bArr5[i37] = (byte) i34;
                                byte[] bArr6 = MainActivity.this.bCropPlane;
                                int i38 = i31 + 1;
                                if (i35 < 0) {
                                    i35 = 0;
                                } else if (i35 > 255) {
                                    i35 = 255;
                                }
                                bArr6[i38] = (byte) i35;
                            }
                        }
                        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
                        if (MainActivity.this.channelExecutor != null && !MainActivity.this.channelExecutor.isShutdown()) {
                            final CountDownLatch countDownLatch = new CountDownLatch(3);
                            ExecutorService executorService = MainActivity.this.channelExecutor;
                            final int i39 = this.val$cropW;
                            final int i40 = this.val$cropH;
                            executorService.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        Result resultDecode2 = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(MainActivity.this.rCropPlane, i39, i40, 0, 0, i39, i40, false))), MainActivity.this.scannerHints);
                                        if (resultDecode2 != null && resultDecode2.getText() != null) {
                                            atomicBoolean.set(true);
                                            final String text2 = resultDecode2.getText();
                                            Log.d("SoundboardScanner", "Decoded RGB [RED]: " + text2.substring(0, Math.min(35, text2.length())));
                                            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.1.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    MainActivity.this.handleDecodedQrText(text2);
                                                }
                                            });
                                        }
                                    } catch (Throwable th) {
                                    } finally {
                                        countDownLatch.countDown();
                                    }
                                }
                            });
                            ExecutorService executorService2 = MainActivity.this.channelExecutor;
                            final int i41 = this.val$cropW;
                            final int i42 = this.val$cropH;
                            executorService2.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        Result resultDecode2 = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(MainActivity.this.gCropPlane, i41, i42, 0, 0, i41, i42, false))), MainActivity.this.scannerHints);
                                        if (resultDecode2 != null && resultDecode2.getText() != null) {
                                            atomicBoolean.set(true);
                                            final String text2 = resultDecode2.getText();
                                            Log.d("SoundboardScanner", "Decoded RGB [GREEN]: " + text2.substring(0, Math.min(35, text2.length())));
                                            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.2.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    MainActivity.this.handleDecodedQrText(text2);
                                                }
                                            });
                                        }
                                    } catch (Throwable th) {
                                    } finally {
                                        countDownLatch.countDown();
                                    }
                                }
                            });
                            ExecutorService executorService3 = MainActivity.this.channelExecutor;
                            final int i43 = this.val$cropW;
                            final int i44 = this.val$cropH;
                            executorService3.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.3
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        Result resultDecode2 = new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(new PlanarYUVLuminanceSource(MainActivity.this.bCropPlane, i43, i44, 0, 0, i43, i44, false))), MainActivity.this.scannerHints);
                                        if (resultDecode2 != null && resultDecode2.getText() != null) {
                                            atomicBoolean.set(true);
                                            final String text2 = resultDecode2.getText();
                                            Log.d("SoundboardScanner", "Decoded RGB [BLUE]: " + text2.substring(0, Math.min(35, text2.length())));
                                            MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.111.1.3.1
                                                @Override // java.lang.Runnable
                                                public void run() {
                                                    MainActivity.this.handleDecodedQrText(text2);
                                                }
                                            });
                                        }
                                    } catch (Throwable th) {
                                    } finally {
                                        countDownLatch.countDown();
                                    }
                                }
                            });
                            try {
                                if (!countDownLatch.await(300L, TimeUnit.MILLISECONDS)) {
                                    Log.w("SoundboardScanner", "Channel decode latch timed out after 300ms");
                                }
                            } catch (InterruptedException e3) {
                            }
                            if (atomicBoolean.get()) {
                                MainActivity.this.lastDecodeTime = System.currentTimeMillis();
                                System.arraycopy(this.val$currentFrameSamples, 0, MainActivity.this.lastDecodedLumaSamples, 0, 64);
                                MainActivity.this.hasDecodedBefore = true;
                            }
                        }
                    }
                } catch (Throwable th) {
                    Log.e("SoundboardScanner", "Error decoding preview: " + th.getMessage(), th);
                } finally {
                    if (MainActivity.this.scannerCamera != null) {
                        try {
                            MainActivity.this.scannerCamera.addCallbackBuffer(this.val$data);
                        } catch (Throwable th2) {
                        }
                    }
                    MainActivity.this.isDecodingFrame.set(false);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChannelRotationFilter(ImageView imageView, int i) {
        if (imageView != null) {
            int i2 = (i - 1) % 3;
            if (i2 == 0) {
                imageView.clearColorFilter();
                AppLog.d("QR_SENDER", "Loop #" + i + ": Normal Color Assignment [R=0, G=1, B=2]");
            } else if (i2 == 1) {
                imageView.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[]{0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f})));
                AppLog.i("QR_SENDER", "Loop #" + i + ": CYCLIC ROTATION +1 [Red<-Blue, Green<-Red, Blue<-Green] (delivers Red/Blue chunks to Green channel)");
            } else {
                imageView.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(new float[]{0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f})));
                AppLog.i("QR_SENDER", "Loop #" + i + ": CYCLIC ROTATION +2 [Red<-Green, Green<-Blue, Blue<-Red] (delivers remaining chunks to Green channel)");
            }
        }
    }

    private void lockCameraAeAwb() {
        boolean z = true;
        if (this.scannerCamera != null) {
            try {
                Camera.Parameters parameters = this.scannerCamera.getParameters();
                boolean z2 = false;
                if (parameters.isAutoExposureLockSupported() && !parameters.getAutoExposureLock()) {
                    parameters.setAutoExposureLock(true);
                    z2 = true;
                }
                if (!parameters.isAutoWhiteBalanceLockSupported() || parameters.getAutoWhiteBalanceLock()) {
                    z = z2;
                } else {
                    parameters.setAutoWhiteBalanceLock(true);
                }
                if (z) {
                    this.scannerCamera.setParameters(parameters);
                    AppLog.i("QR_SCANNER", "Camera AE/AWB locked on active stream (prevents color hunting)");
                }
            } catch (Throwable th) {
                Log.w("SoundboardScanner", "Failed locking AE/AWB: " + th.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopCamera() {
        if (this.scannerCamera != null) {
            try {
                Camera.Parameters parameters = this.scannerCamera.getParameters();
                if (parameters.isAutoExposureLockSupported() && parameters.getAutoExposureLock()) {
                    parameters.setAutoExposureLock(false);
                }
                if (parameters.isAutoWhiteBalanceLockSupported() && parameters.getAutoWhiteBalanceLock()) {
                    parameters.setAutoWhiteBalanceLock(false);
                }
                this.scannerCamera.setParameters(parameters);
            } catch (Throwable th) {
            }
            try {
                this.scannerCamera.setPreviewCallbackWithBuffer(null);
                this.scannerCamera.setPreviewCallback(null);
                this.scannerCamera.stopPreview();
                this.scannerCamera.release();
            } catch (Throwable th2) {
            }
            this.scannerCamera = null;
        }
        if (this.rxAcousticTransmitter != null) {
            this.rxAcousticTransmitter.release();
            this.rxAcousticTransmitter = null;
        }
        this.previewWidth = 0;
        this.previewHeight = 0;
        this.rCropPlane = null;
        this.gCropPlane = null;
        this.bCropPlane = null;
        this.hasDecodedBefore = false;
        this.lastDecodeTime = 0L;
        Arrays.fill(this.lastDecodedLumaSamples, 0);
        this.rxParity = null;
        this.rxFecRecoveredCount = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void triggerTouchToFocus(float f, float f2, int i, int i2) {
        if (this.scannerFocusRing != null) {
            this.scannerFocusRing.setX(f - (this.scannerFocusRing.getWidth() / 2.0f));
            this.scannerFocusRing.setY(f2 - (this.scannerFocusRing.getHeight() / 2.0f));
            this.scannerFocusRing.setVisibility(0);
            this.scannerFocusRing.setScaleX(1.4f);
            this.scannerFocusRing.setScaleY(1.4f);
            this.scannerFocusRing.setAlpha(1.0f);
            this.scannerFocusRing.animate().scaleX(1.0f).scaleY(1.0f).alpha(0.0f).setDuration(750L).withEndAction(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.112
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.scannerFocusRing.setVisibility(8);
                }
            }).start();
        }
        if (this.scannerCamera != null) {
            try {
                Camera.Parameters parameters = this.scannerCamera.getParameters();
                if (parameters.getMaxNumFocusAreas() > 0) {
                    int iClamp = clamp((int) (((f2 / i2) * 2000.0f) - 1000.0f), -1000, 1000);
                    int iClamp2 = clamp(-((int) (((f / i) * 2000.0f) - 1000.0f)), -1000, 1000);
                    Rect rect = new Rect(clamp(iClamp - 120, -1000, 1000), clamp(iClamp2 - 120, -1000, 1000), clamp(iClamp + 120, -1000, 1000), clamp(iClamp2 + 120, -1000, 1000));
                    parameters.setFocusAreas(Collections.singletonList(new Camera.Area(rect, 1000)));
                    if (parameters.getMaxNumMeteringAreas() > 0) {
                        parameters.setMeteringAreas(Collections.singletonList(new Camera.Area(rect, 1000)));
                    }
                }
                List<String> supportedFocusModes = parameters.getSupportedFocusModes();
                if (supportedFocusModes != null && supportedFocusModes.contains("auto")) {
                    parameters.setFocusMode("auto");
                }
                this.scannerCamera.setParameters(parameters);
                this.scannerCamera.autoFocus(new Camera.AutoFocusCallback() { // from class: com.nopeprosonly.opensound.MainActivity.113
                    @Override // android.hardware.Camera.AutoFocusCallback
                    public void onAutoFocus(boolean z, Camera camera) {
                    }
                });
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }

    private static int clamp(int i, int i2, int i3) {
        if (i < i2) {
            return i2;
        }
        return i > i3 ? i3 : i;
    }

    private static int findClosestRatioIndex(List<Integer> list, int i) {
        int i2 = -1;
        int i3 = Integer.MAX_VALUE;
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 < list.size()) {
                int iAbs = Math.abs(list.get(i5).intValue() - i);
                if (iAbs < i3) {
                    i3 = iAbs;
                    i2 = i5;
                }
                i4 = i5 + 1;
            } else {
                return i2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDecodedQrText(String str) {
        String str2;
        String str3;
        int i;
        int i2;
        long j;
        long j2;
        boolean zEquals;
        byte[] bArrDecode;
        String strDecode;
        int i3;
        boolean z;
        String str4;
        if (str != null && str.startsWith("SNDQ|")) {
            try {
                int i4 = 0;
                int i5 = 0;
                int i6 = 0;
                if (str.startsWith("SNDQ|3|")) {
                    int iIndexOf = str.indexOf(58);
                    if (iIndexOf != -1) {
                        String[] strArrSplit = str.substring(0, iIndexOf).split(Pattern.quote("|"));
                        if (strArrSplit.length >= 13) {
                            str2 = strArrSplit[2];
                            str3 = strArrSplit[3];
                            i4 = Integer.parseInt(strArrSplit[4]);
                            i5 = Integer.parseInt(strArrSplit[5]);
                            i = Integer.parseInt(strArrSplit[6]);
                            i2 = Integer.parseInt(strArrSplit[7]);
                            i6 = Integer.parseInt(strArrSplit[8]);
                            j = Long.parseLong(strArrSplit[9]);
                            j2 = Long.parseLong(strArrSplit[10]);
                            zEquals = "1".equals(strArrSplit[11]);
                            strDecode = Uri.decode(strArrSplit[12]);
                            int i7 = Integer.parseInt(strArrSplit[13]);
                            byte[] bytes = str.substring(iIndexOf + 1).getBytes("ISO-8859-1");
                            if (bytes.length >= i7) {
                                if (bytes.length > i7) {
                                    byte[] bArr = new byte[i7];
                                    System.arraycopy(bytes, 0, bArr, 0, i7);
                                    bArrDecode = bArr;
                                } else {
                                    bArrDecode = bytes;
                                }
                            } else {
                                return;
                            }
                        } else {
                            return;
                        }
                    } else {
                        return;
                    }
                } else if (str.startsWith("SNDQ|2|")) {
                    int iIndexOf2 = str.indexOf(58);
                    if (iIndexOf2 != -1) {
                        String[] strArrSplit2 = str.substring(0, iIndexOf2).split(Pattern.quote("|"));
                        if (strArrSplit2.length >= 10) {
                            str2 = strArrSplit2[2];
                            str3 = "D";
                            i = Integer.parseInt(strArrSplit2[3]);
                            i2 = Integer.parseInt(strArrSplit2[4]);
                            j = Long.parseLong(strArrSplit2[5]);
                            j2 = Long.parseLong(strArrSplit2[6]);
                            zEquals = "1".equals(strArrSplit2[7]);
                            strDecode = Uri.decode(strArrSplit2[8]);
                            int i8 = Integer.parseInt(strArrSplit2[9]);
                            byte[] bytes2 = str.substring(iIndexOf2 + 1).getBytes("ISO-8859-1");
                            if (bytes2.length >= i8) {
                                if (bytes2.length > i8) {
                                    byte[] bArr2 = new byte[i8];
                                    System.arraycopy(bytes2, 0, bArr2, 0, i8);
                                    bArrDecode = bArr2;
                                } else {
                                    bArrDecode = bytes2;
                                }
                            } else {
                                return;
                            }
                        } else {
                            return;
                        }
                    } else {
                        return;
                    }
                } else if (str.startsWith("SNDQ|1|")) {
                    String[] strArrSplit3 = str.split(Pattern.quote("|"), 9);
                    if (strArrSplit3.length >= 9) {
                        str2 = strArrSplit3[2];
                        str3 = "D";
                        i = Integer.parseInt(strArrSplit3[3]);
                        i2 = Integer.parseInt(strArrSplit3[4]);
                        j = Long.parseLong(strArrSplit3[5]);
                        j2 = Long.parseLong(strArrSplit3[6]);
                        zEquals = false;
                        String strDecode2 = Uri.decode(strArrSplit3[7]);
                        bArrDecode = Base64.decode(strArrSplit3[8], 2);
                        strDecode = strDecode2;
                    } else {
                        return;
                    }
                } else {
                    return;
                }
                CRC32 crc32 = new CRC32();
                crc32.update(bArrDecode);
                if (crc32.getValue() != j2) {
                    AppLog.w("QR_SCANNER", "CRC mismatch on incoming chunk " + i + "! Expected: " + j2 + ", Got: " + crc32.getValue());
                    return;
                }
                if (this.rxFirstFrameTimeMs == 0) {
                    this.rxFirstFrameTimeMs = System.currentTimeMillis();
                    this.rxLastFrameTimeMs = this.rxFirstFrameTimeMs;
                    lockCameraAeAwb();
                    AppLog.i("QR_SCANNER", "=======================================================");
                    AppLog.i("QR_SCANNER", "FIRST FRAME DETECTED! Reception clock started at " + this.rxFirstFrameTimeMs + " ms");
                    AppLog.i("QR_SCANNER", "Stream metadata: fileId=" + str2 + ", totalChunks=" + i2 + ", totalBytes=" + i6 + ", name=[" + strDecode + "]");
                    AppLog.i("QR_SCANNER", "=======================================================");
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                long j3 = jCurrentTimeMillis - this.rxLastFrameTimeMs;
                long j4 = jCurrentTimeMillis - this.rxFirstFrameTimeMs;
                this.rxLastFrameTimeMs = jCurrentTimeMillis;
                this.rxFrameCount++;
                AppLog.d("QR_SCANNER", "INCOMING FRAME #" + this.rxFrameCount + ": type=" + str3 + ", chunk=" + (i + 1) + "/" + i2 + ", block=" + i4 + ", seq=" + i5 + ", bytes=" + (bArrDecode != null ? bArrDecode.length : 0) + ", Δprev=" + j3 + "ms, totalTime=" + j4 + "ms");
                if (this.rxFileId == null || !this.rxFileId.equals(str2)) {
                    this.rxFileId = str2;
                    this.rxFileName = strDecode;
                    this.rxTotalChunks = i2;
                    this.rxTotalBytes = i6;
                    this.rxGlobalCrc = j;
                    this.rxIsCompressed = zEquals;
                    this.rxChunks = new byte[i2][];
                    int iCeil = (int) Math.ceil(((double) i2) / 12.0d);
                    int i9 = iCeil < 1 ? 1 : iCeil;
                    this.rxParity = (byte[][][]) Array.newInstance((Class<?>) byte[].class, i9, 3);
                    this.rxBlockAcked = new boolean[i9];
                    this.rxLastAckTime = new long[i9];
                    this.rxFecRecoveredCount = 0;
                    this.rxReceivedCount = 0;
                    this.rxLoopNum = 1;
                    this.rxHighestSeqSeen = i >= 0 ? i : 0;
                    this.scannerTvSoundName.setText("Receiving: [" + this.rxFileName + "]");
                    this.scannerProgressBar.setMax(i2);
                    this.scannerProgressBar.setProgress(0);
                    this.scannerTvProgressText.setText("0 / " + i2 + " frames (0%)");
                    if (str2.endsWith("_rgb")) {
                        this.scannerTvStatus.setText("⚡ RGB 3x Optical Fountain Stream (" + i2 + " chunks" + (zEquals ? ", ZLIB" : "") + "). Capturing...");
                    } else {
                        this.scannerTvStatus.setText("🏁 Standard B&W Stream (" + i2 + " chunks" + (zEquals ? ", ZLIB" : "") + "). Capturing...");
                    }
                    this.scannerLayoutChips.removeAllViews();
                    int iApplyDimension = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
                    int iApplyDimension2 = (int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics());
                    int iApplyDimension3 = (int) TypedValue.applyDimension(1, 4.0f, getResources().getDisplayMetrics());
                    for (int i10 = 0; i10 < i2; i10++) {
                        TextView textView = new TextView(this);
                        textView.setText(String.valueOf(i10 + 1));
                        textView.setTextColor(-3488560);
                        textView.setTextSize(11.0f);
                        textView.setBackgroundResource(R.drawable.chip_frame_pending);
                        textView.setPadding(iApplyDimension, iApplyDimension2, iApplyDimension, iApplyDimension2);
                        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                        layoutParams.rightMargin = iApplyDimension3;
                        textView.setLayoutParams(layoutParams);
                        this.scannerLayoutChips.addView(textView);
                    }
                }
                if (i >= 0) {
                    if (i < this.rxHighestSeqSeen && this.rxReceivedCount < this.rxTotalChunks) {
                        this.rxLoopNum++;
                        this.scannerTvLoops.setText("Loop #" + this.rxLoopNum);
                    }
                    this.rxHighestSeqSeen = i;
                }
                boolean z2 = false;
                if ("D".equals(str3) && i >= 0 && i < this.rxTotalChunks) {
                    if (this.rxChunks[i] == null) {
                        this.rxChunks[i] = bArrDecode;
                        this.rxReceivedCount++;
                        z2 = true;
                        View childAt = this.scannerLayoutChips.getChildAt(i);
                        if (childAt instanceof TextView) {
                            TextView textView2 = (TextView) childAt;
                            textView2.setText(String.valueOf(i + 1) + " ✓");
                            textView2.setTextColor(-1);
                            textView2.setBackgroundResource(R.drawable.chip_frame_done);
                        }
                    }
                } else if ("P".equals(str3) && (i3 = i5 - 12) >= 0 && i3 < 3 && this.rxParity != null && i4 < this.rxParity.length) {
                    this.rxParity[i4][i3] = bArrDecode;
                }
                if (this.rxParity != null && i4 < this.rxParity.length) {
                    int i11 = i4 * 12;
                    int iCeil2 = (int) Math.ceil(((double) Math.min(12, this.rxTotalChunks - i11)) / 3.0d);
                    int i12 = 0;
                    while (i12 < 3) {
                        if (this.rxParity[i4][i12] != null) {
                            int i13 = -1;
                            int i14 = 0;
                            int i15 = 0;
                            while (i15 < iCeil2) {
                                int i16 = (i15 * 3) + i11 + i12;
                                if (i16 >= this.rxTotalChunks || this.rxChunks[i16] != null) {
                                    i16 = i13;
                                } else {
                                    i14++;
                                }
                                i15++;
                                i13 = i16;
                            }
                            if (i14 != 1 || i13 < 0) {
                                z = z2;
                            } else {
                                byte[] bArr3 = new byte[250];
                                System.arraycopy(this.rxParity[i4][i12], 0, bArr3, 0, 250);
                                for (int i17 = 0; i17 < iCeil2; i17++) {
                                    int i18 = (i17 * 3) + i11 + i12;
                                    if (i18 < this.rxTotalChunks && i18 != i13 && this.rxChunks[i18] != null) {
                                        byte[] bArr4 = this.rxChunks[i18];
                                        for (int i19 = 0; i19 < 250; i19++) {
                                            bArr3[i19] = (byte) (bArr3[i19] ^ bArr4[i19]);
                                        }
                                    }
                                }
                                this.rxChunks[i13] = bArr3;
                                this.rxReceivedCount++;
                                this.rxFecRecoveredCount++;
                                StringBuilder sbAppend = new StringBuilder("⚡ FEC RECOVERED chunk #").append(i13 + 1).append(" via channel ");
                                if (i12 == 0) {
                                    str4 = "RED";
                                } else {
                                    str4 = i12 == 1 ? "GREEN" : "BLUE";
                                }
                                Log.d("SoundboardScanner", sbAppend.append(str4).append(" in block ").append(i4).toString());
                                View childAt2 = this.scannerLayoutChips.getChildAt(i13);
                                if (childAt2 instanceof TextView) {
                                    TextView textView3 = (TextView) childAt2;
                                    textView3.setText(String.valueOf(i13 + 1) + " ⚡");
                                    textView3.setTextColor(-16711800);
                                    textView3.setBackgroundResource(R.drawable.chip_frame_done);
                                }
                                z = true;
                            }
                        } else {
                            z = z2;
                        }
                        i12++;
                        z2 = z;
                    }
                    int i20 = i4 * 12;
                    int iMin = Math.min(12, this.rxTotalChunks - i20);
                    boolean z3 = true;
                    for (int i21 = 0; i21 < iMin; i21++) {
                        if (this.rxChunks[i20 + i21] == null) {
                            z3 = false;
                            break;
                        }
                    }
                    if (z3 && this.rxBlockAcked != null && i4 < this.rxBlockAcked.length) {
                        long jCurrentTimeMillis2 = System.currentTimeMillis();
                        if (!this.rxBlockAcked[i4]) {
                            this.rxBlockAcked[i4] = true;
                            this.rxLastAckTime[i4] = jCurrentTimeMillis2;
                            if (this.rxAcousticTransmitter != null) {
                                this.rxAcousticTransmitter.sendAck(i4);
                                AppLog.i("ACOUSTIC", "Block #" + (i4 + 1) + " (ID=" + i4 + ") 100% complete! Emitted Acoustic ACK chirp");
                            }
                        } else if (jCurrentTimeMillis2 - this.rxLastAckTime[i4] > 700) {
                            this.rxLastAckTime[i4] = jCurrentTimeMillis2;
                            if (this.rxAcousticTransmitter != null) {
                                this.rxAcousticTransmitter.sendAck(i4);
                                AppLog.i("ACOUSTIC", "Sender still broadcasting completed Block #" + (i4 + 1) + "! Re-emitted Acoustic ACK");
                            }
                        }
                    }
                }
                if (z2) {
                    this.scannerProgressBar.setProgress(this.rxReceivedCount);
                    this.scannerTvProgressText.setText(String.valueOf(this.rxReceivedCount) + " / " + this.rxTotalChunks + " frames (" + ((int) ((((double) this.rxReceivedCount) / ((double) this.rxTotalChunks)) * 100.0d)) + "%)" + (this.rxFecRecoveredCount > 0 ? " (⚡" + this.rxFecRecoveredCount + " FEC)" : ""));
                    ArrayList arrayList = new ArrayList();
                    for (int i22 = 0; i22 < this.rxTotalChunks; i22++) {
                        if (this.rxChunks[i22] == null) {
                            arrayList.add(Integer.valueOf(i22 + 1));
                        }
                    }
                    if (!arrayList.isEmpty()) {
                        if (arrayList.size() <= 4) {
                            this.scannerTvMissingHint.setText("Waiting for frame: " + arrayList.toString() + " or parity droplet...");
                        } else {
                            this.scannerTvMissingHint.setText("Missing " + arrayList.size() + " frames. Keep camera pointed...");
                        }
                    } else {
                        this.scannerTvMissingHint.setText("All frames captured! Assembling...");
                    }
                    if (this.rxReceivedCount >= this.rxTotalChunks) {
                        finishReassembly();
                    }
                }
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }

    private void finishReassembly() {
        byte[] byteArray;
        double d = 0.0d;
        try {
            this.rxIsFinished = true;
            if (this.rxAcousticTransmitter != null) {
                this.rxAcousticTransmitter.sendAllDoneBurst();
                AppLog.i("ACOUSTIC", "Transfer 100% finished! Emitted Acoustic ALL_DONE burst (3x)!");
            }
            long jCurrentTimeMillis = System.currentTimeMillis() - this.rxFirstFrameTimeMs;
            double d2 = jCurrentTimeMillis / 1000.0d;
            double d3 = (this.rxTotalBytes <= 0 || d2 <= 0.0d) ? 0.0d : (((double) this.rxTotalBytes) / 1024.0d) / d2;
            if (this.rxFrameCount > 0 && d2 > 0.0d) {
                d = ((double) this.rxFrameCount) / d2;
            }
            AppLog.i("QR_SCANNER", "=======================================================");
            AppLog.i("QR_SCANNER", "OPTICAL SCANNER REASSEMBLY COMPLETED SUCCESSFULLY!");
            AppLog.i("QR_SCANNER", "Time between FIRST FRAME and LAST FRAME: " + jCurrentTimeMillis + " ms (" + String.format(Locale.US, "%.3f", Double.valueOf(d2)) + " seconds)");
            AppLog.i("QR_SCANNER", "Total incoming frames received: " + this.rxFrameCount + " | Chunks required: " + this.rxTotalChunks);
            AppLog.i("QR_SCANNER", "Effective Reception Frame Rate: " + String.format(Locale.US, "%.2f", Double.valueOf(d)) + " FPS");
            AppLog.i("QR_SCANNER", "Payload size: " + this.rxTotalBytes + " bytes | Average Throughput: " + String.format(Locale.US, "%.2f", Double.valueOf(d3)) + " KB/s | FEC recovered: " + this.rxFecRecoveredCount);
            AppLog.i("QR_SCANNER", "=======================================================");
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            int i = this.rxTotalBytes > 0 ? this.rxTotalBytes : Integer.MAX_VALUE;
            for (int i2 = 0; i2 < this.rxTotalChunks; i2++) {
                if (this.rxChunks[i2] != null) {
                    if (this.rxTotalBytes > 0) {
                        int iMin = Math.min(i, Math.min(250, this.rxChunks[i2].length));
                        byteArrayOutputStream.write(this.rxChunks[i2], 0, iMin);
                        i -= iMin;
                    } else {
                        byteArrayOutputStream.write(this.rxChunks[i2]);
                    }
                } else {
                    return;
                }
            }
            byte[] byteArray2 = byteArrayOutputStream.toByteArray();
            if (this.rxIsCompressed) {
                try {
                    Inflater inflater = new Inflater();
                    inflater.setInput(byteArray2);
                    ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream(byteArray2.length * 2);
                    byte[] bArr = new byte[8192];
                    while (!inflater.finished()) {
                        byteArrayOutputStream2.write(bArr, 0, inflater.inflate(bArr));
                    }
                    inflater.end();
                    byteArray = byteArrayOutputStream2.toByteArray();
                } catch (Throwable th) {
                    return;
                }
            } else {
                byteArray = byteArray2;
            }
            CRC32 crc32 = new CRC32();
            crc32.update(byteArray);
            if (crc32.getValue() == this.rxGlobalCrc) {
                try {
                    Vibrator vibrator = (Vibrator) getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(300L);
                    }
                } catch (Throwable th2) {
                }
                File file = new File(getFilesDir(), "sounds");
                file.mkdirs();
                String str = "t_" + System.currentTimeMillis();
                File file2 = new File(file, "sound_" + str + ".dat");
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                fileOutputStream.write(byteArray);
                fileOutputStream.close();
                final SoundTile soundTile = new SoundTile(str, this.rxFileName, "file", "", file2.getAbsolutePath(), "");
                runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.114
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.tiles.add(soundTile);
                        MainActivity.this.saveTiles();
                        MainActivity.this.renderGrid();
                        if (MainActivity.this.qrScannerDialog != null) {
                            MainActivity.this.qrScannerDialog.dismiss();
                        }
                        AppLog.i("INIT", "New sound [" + MainActivity.this.rxFileName + "] saved and rendered to soundboard grid!");
                    }
                });
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("🎉 Sound Received Successfully!");
                builder.setMessage("Sound: [" + this.rxFileName + "] \nSize: " + (byteArray.length / AcousticBackchannel.WINDOW_SIZE) + " KB" + (this.rxIsCompressed ? " (streamed " + (byteArray2.length / AcousticBackchannel.WINDOW_SIZE) + " KB compressed)" : "") + "\nReassembled from: " + this.rxTotalChunks + " frames (" + this.rxLoopNum + " loops)" + (this.rxFecRecoveredCount > 0 ? " (⚡ " + this.rxFecRecoveredCount + " FEC recovered)" : "") + "\n\nAdded to your Soundboard and ready to play!");
                builder.setPositiveButton("Awesome!", (DialogInterface.OnClickListener) null);
                builder.show();
                if (this.rxFecRecoveredCount > 0) {
                    String str2 = " (" + this.rxFecRecoveredCount + " frames recovered via ⚡ FEC)";
                }
            }
        } catch (Throwable th3) {
            th3.printStackTrace();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        int gridColumns = getGridColumns();
        if (gridColumns != this.gridColumns) {
            this.gridColumns = gridColumns;
            renderGrid();
        }
        if (!this.isNfcSharing) {
            enableNfcReaderMode();
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        disableNfcReaderMode();
        stopAllAudio();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        disableNfcReaderMode();
        SoundboardHceService.clearTransfer();
        stopAllAudio();
        if (this.qrAnimHandler != null) {
            this.qrAnimHandler.removeCallbacksAndMessages(null);
            this.qrAnimHandler = null;
        }
        stopCamera();
        if (this.scannerExecutor != null) {
            this.scannerExecutor.shutdown();
            this.scannerExecutor = null;
        }
        if (this.channelExecutor != null) {
            this.channelExecutor.shutdownNow();
            this.channelExecutor = null;
        }
        super.onDestroy();
    }

    private void startAcousticAckListener() {
        if (this.senderActiveFrameIndices != null && this.senderFrameBlockMap != null) {
            if (this.acousticReceiver != null) {
                this.acousticReceiver.stop();
                this.acousticReceiver = null;
            }
            this.acousticReceiver = new AcousticBackchannel.Receiver(new AcousticBackchannel.AckListener() { // from class: com.nopeprosonly.opensound.MainActivity.115
                @Override // com.nopeprosonly.opensound.MainActivity.AcousticBackchannel.AckListener
                public void onAckReceived(final int i) {
                    MainActivity.this.runOnUiThread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.115.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (MainActivity.this.senderBlockAcked != null && MainActivity.this.senderActiveFrameIndices != null && MainActivity.this.senderFrameBlockMap != null) {
                                if (i >= 0 && i < MainActivity.this.senderTotalBlocks) {
                                    if (!MainActivity.this.senderBlockAcked[i]) {
                                        MainActivity.this.senderBlockAcked[i] = true;
                                        synchronized (MainActivity.this.senderActiveFrameIndices) {
                                            MainActivity.this.senderActiveFrameIndices.clear();
                                            for (int i2 = 0; i2 < MainActivity.this.senderFrameBlockMap.length; i2++) {
                                                int i3 = MainActivity.this.senderFrameBlockMap[i2];
                                                if (i3 >= 0 && i3 < MainActivity.this.senderTotalBlocks && !MainActivity.this.senderBlockAcked[i3]) {
                                                    MainActivity.this.senderActiveFrameIndices.add(Integer.valueOf(i2));
                                                }
                                            }
                                        }
                                        int i4 = 0;
                                        for (boolean z : MainActivity.this.senderBlockAcked) {
                                            if (z) {
                                                i4++;
                                            }
                                        }
                                        int i5 = MainActivity.this.senderTotalBlocks - i4;
                                        AppLog.i("ACOUSTIC", "⚡ FOCUS MODE ACTIVATED! Block #" + (i + 1) + " ACKed. Remaining: " + i5 + "/" + MainActivity.this.senderTotalBlocks + " blocks (" + MainActivity.this.senderActiveFrameIndices.size() + " frames)");
                                        if (MainActivity.this.senderTvFrameInfo != null) {
                                            MainActivity.this.senderTvFrameInfo.setText("⚡ Focus Mode: Block #" + (i + 1) + " ACKed! (" + i5 + " blocks left)");
                                        }
                                        if (i5 == 0) {
                                            AppLog.i("ACOUSTIC", "🎉 All " + MainActivity.this.senderTotalBlocks + " blocks ACKed! Stopping transmitter.");
                                            if (MainActivity.this.senderTvFrameInfo != null) {
                                                MainActivity.this.senderTvFrameInfo.setText("🎉 Transfer Completed! All blocks received.");
                                            }
                                            if (MainActivity.this.qrAnimHandler != null) {
                                                MainActivity.this.qrAnimHandler.removeCallbacksAndMessages(null);
                                            }
                                            try {
                                                Vibrator vibrator = (Vibrator) MainActivity.this.getSystemService("vibrator");
                                                if (vibrator != null) {
                                                    vibrator.vibrate(300L);
                                                    return;
                                                }
                                                return;
                                            } catch (Throwable th) {
                                                return;
                                            }
                                        }
                                        return;
                                    }
                                    return;
                                }
                                if (i == 35) {
                                    AppLog.i("ACOUSTIC", "🎉 Acoustic ALL_DONE ACK confirmed! Receiver has 100% of data.");
                                    if (MainActivity.this.senderTvFrameInfo != null) {
                                        MainActivity.this.senderTvFrameInfo.setText("🎉 Transfer Completed! Verified via Acoustic Backchannel.");
                                    }
                                    if (MainActivity.this.qrAnimHandler != null) {
                                        MainActivity.this.qrAnimHandler.removeCallbacksAndMessages(null);
                                    }
                                    try {
                                        Vibrator vibrator2 = (Vibrator) MainActivity.this.getSystemService("vibrator");
                                        if (vibrator2 != null) {
                                            vibrator2.vibrate(300L);
                                        }
                                    } catch (Throwable th2) {
                                    }
                                }
                            }
                        }
                    });
                }
            });
            this.acousticReceiver.start();
        }
    }

    public static class AcousticBackchannel {
        public static final int MAX_SYMBOLS = 36;
        public static final int PREAMBLE_COL_BIN = 428;
        public static final int PREAMBLE_ROW_BIN = 340;
        public static final int SAMPLE_RATE = 44100;
        public static final int SYMBOL_ALL_DONE = 35;
        public static final int WINDOW_SIZE = 1024;
        public static final int[] ROW_BINS = {350, 356, 362, 368, 374, 380};
        public static final int[] COL_BINS = {388, 394, 400, 406, 412, 418};
        private static final double PRE_ROW_COEFF = Math.cos(2.086213871524472d) * 2.0d;
        private static final double PRE_COL_COEFF = Math.cos(2.6261751088602177d) * 2.0d;
        private static final double[] ROW_COEFFS = new double[ROW_BINS.length];
        private static final double[] COL_COEFFS = new double[COL_BINS.length];

        public interface AckListener {
            void onAckReceived(int i);
        }

        static {
            for (int i = 0; i < ROW_BINS.length; i++) {
                ROW_COEFFS[i] = Math.cos((((double) ROW_BINS[i]) * 6.283185307179586d) / 1024.0d) * 2.0d;
            }
            for (int i2 = 0; i2 < COL_BINS.length; i2++) {
                COL_COEFFS[i2] = Math.cos((((double) COL_BINS[i2]) * 6.283185307179586d) / 1024.0d) * 2.0d;
            }
        }

        public static double goertzel(short[] sArr, int i, int i2, double d) {
            int i3 = 0;
            double d2 = 0.0d;
            double d3 = 0.0d;
            while (i3 < i2) {
                double d4 = ((double) sArr[i + i3]) + ((d * d3) - d2);
                i3++;
                d2 = d3;
                d3 = d4;
            }
            return ((d3 * d3) + (d2 * d2)) - ((d2 * d3) * d);
        }

        public static class Transmitter {
            private final ExecutorService exec = Executors.newSingleThreadExecutor();
            private final AtomicInteger queueSize = new AtomicInteger(0);

            public void sendAck(final int i) {
                if (i == 35 || this.queueSize.get() < 3) {
                    this.queueSize.incrementAndGet();
                    this.exec.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.AcousticBackchannel.Transmitter.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                Transmitter.this.playPacket(i);
                                Thread.sleep(80L);
                                Transmitter.this.playPacket(i);
                                Thread.sleep(80L);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            } finally {
                                Transmitter.this.queueSize.decrementAndGet();
                            }
                        }
                    });
                }
            }

            public void sendAllDoneBurst() {
                this.exec.execute(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.AcousticBackchannel.Transmitter.2
                    @Override // java.lang.Runnable
                    public void run() {
                        for (int i = 0; i < 4; i++) {
                            Transmitter.this.playPacket(35);
                            try {
                                Thread.sleep(100L);
                            } catch (Throwable th) {
                            }
                        }
                    }
                });
            }

            /* JADX INFO: Access modifiers changed from: private */
            public synchronized void playPacket(int i) {
                if (i >= 0 && i < 36) {
                    try {
                        short[] sArr = new short[5070];
                        double d = (((double) AcousticBackchannel.ROW_BINS[i / 6]) * 44100.0d) / 1024.0d;
                        double d2 = (((double) AcousticBackchannel.COL_BINS[i % 6]) * 44100.0d) / 1024.0d;
                        for (int i2 = 0; i2 < 1984; i2++) {
                            double d3 = ((double) i2) / 44100.0d;
                            sArr[i2] = (short) (((Math.sin(d3 * 6.283185307179586d * 18432.421875d) * 0.5d) + (0.5d * Math.sin(6.283185307179586d * 14642.578125d * d3))) * 0.5d * (1.0d - Math.cos((6.283185307179586d * ((double) i2)) / ((double) 1983))) * 32700.0d);
                        }
                        for (int i3 = 0; i3 < 2425; i3++) {
                            double d4 = ((double) i3) / 44100.0d;
                            sArr[i3 + 2645] = (short) (((Math.sin(d4 * 6.283185307179586d * d2) * 0.5d) + (0.5d * Math.sin(6.283185307179586d * d * d4))) * 0.5d * (1.0d - Math.cos((6.283185307179586d * ((double) i3)) / ((double) 2424))) * 32700.0d);
                        }
                        AudioTrack audioTrack = new AudioTrack(3, AcousticBackchannel.SAMPLE_RATE, 4, 2, Math.max(AudioTrack.getMinBufferSize(AcousticBackchannel.SAMPLE_RATE, 4, 2), 10140), 0);
                        audioTrack.write(sArr, 0, 5070);
                        audioTrack.setVolume(1.0f);
                        audioTrack.play();
                        long jCurrentTimeMillis = System.currentTimeMillis();
                        while (audioTrack.getPlayState() == 3 && audioTrack.getPlaybackHeadPosition() < 5070 && System.currentTimeMillis() - jCurrentTimeMillis <= 500) {
                            Thread.sleep(10L);
                        }
                        Thread.sleep(30L);
                        audioTrack.stop();
                        audioTrack.release();
                    } catch (Throwable th) {
                        Log.w("SoundboardAcoustic", "Failed playing acoustic packet: " + th.getMessage());
                    }
                }
            }

            public void release() {
                try {
                    this.exec.shutdownNow();
                } catch (Throwable th) {
                }
            }
        }

        public static class Receiver {
            private final AckListener listener;
            private Thread recordThread = null;
            private volatile boolean isRunning = false;
            private AudioRecord recorder = null;

            public Receiver(AckListener ackListener) {
                this.listener = ackListener;
            }

            public synchronized void start() {
                if (!this.isRunning) {
                    this.isRunning = true;
                    this.recordThread = new Thread(new Runnable() { // from class: com.nopeprosonly.opensound.MainActivity.AcousticBackchannel.Receiver.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Receiver.this.listenLoop();
                        }
                    }, "AcousticReceiverThread");
                    this.recordThread.setPriority(10);
                    this.recordThread.start();
                }
            }

            public synchronized void stop() {
                this.isRunning = false;
                if (this.recorder != null) {
                    try {
                        this.recorder.stop();
                        this.recorder.release();
                    } catch (Throwable th) {
                    }
                    this.recorder = null;
                }
                if (this.recordThread != null) {
                    this.recordThread.interrupt();
                    this.recordThread = null;
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void listenLoop() {
                try {
                    int iMax = Math.max(AudioRecord.getMinBufferSize(AcousticBackchannel.SAMPLE_RATE, 16, 2), 4096);
                    for (int i : new int[]{9, 6, 1}) {
                        try {
                            this.recorder = new AudioRecord(i, AcousticBackchannel.SAMPLE_RATE, 16, 2, iMax);
                            if (this.recorder.getState() == 1) {
                                AppLog.i("ACOUSTIC", "AudioRecord initialized using source=" + i + " (raw wideband audio enabled)");
                                break;
                            } else {
                                this.recorder.release();
                                this.recorder = null;
                            }
                        } catch (Throwable th) {
                        }
                    }
                    if (this.recorder == null || this.recorder.getState() != 1) {
                        AppLog.w("ACOUSTIC", "Failed to initialize AudioRecord with any audio source!");
                        return;
                    }
                    this.recorder.startRecording();
                    AppLog.i("ACOUSTIC", "Acoustic Backchannel Receiver actively listening on 15.0-18.0 kHz...");
                    short[] sArr = new short[512];
                    short[] sArr2 = new short[AcousticBackchannel.WINDOW_SIZE];
                    int i2 = -1;
                    long j = 0;
                    long j2 = 0;
                    boolean z = false;
                    while (this.isRunning && !Thread.currentThread().isInterrupted()) {
                        int i3 = this.recorder.read(sArr, 0, sArr.length);
                        if (i3 > 0) {
                            System.arraycopy(sArr2, i3, sArr2, 0, 1024 - i3);
                            System.arraycopy(sArr, 0, sArr2, 1024 - i3, i3);
                            double dGoertzel = AcousticBackchannel.goertzel(sArr2, 0, AcousticBackchannel.WINDOW_SIZE, AcousticBackchannel.PRE_ROW_COEFF);
                            double dGoertzel2 = AcousticBackchannel.goertzel(sArr2, 0, AcousticBackchannel.WINDOW_SIZE, AcousticBackchannel.PRE_COL_COEFF);
                            double[] dArr = new double[AcousticBackchannel.ROW_BINS.length];
                            double[] dArr2 = new double[AcousticBackchannel.COL_BINS.length];
                            double d = 0.0d;
                            double d2 = 0.0d;
                            int i4 = 0;
                            double d3 = 0.0d;
                            double d4 = 0.0d;
                            for (int i5 = 0; i5 < AcousticBackchannel.ROW_BINS.length; i5++) {
                                dArr[i5] = AcousticBackchannel.goertzel(sArr2, 0, AcousticBackchannel.WINDOW_SIZE, AcousticBackchannel.ROW_COEFFS[i5]);
                                d += dArr[i5];
                                if (dArr[i5] > d3) {
                                    d3 = dArr[i5];
                                    i4 = i5;
                                }
                            }
                            int i6 = 0;
                            for (int i7 = 0; i7 < AcousticBackchannel.COL_BINS.length; i7++) {
                                dArr2[i7] = AcousticBackchannel.goertzel(sArr2, 0, AcousticBackchannel.WINDOW_SIZE, AcousticBackchannel.COL_COEFFS[i7]);
                                d2 += dArr2[i7];
                                if (dArr2[i7] > d4) {
                                    d4 = dArr2[i7];
                                    i6 = i7;
                                }
                            }
                            double length = d / ((double) AcousticBackchannel.ROW_BINS.length);
                            double length2 = d2 / ((double) AcousticBackchannel.COL_BINS.length);
                            long jCurrentTimeMillis = System.currentTimeMillis();
                            if (dGoertzel > length * 3.0d && dGoertzel2 > 3.0d * length2 && dGoertzel > 300000.0d && dGoertzel2 > 300000.0d) {
                                if (!z) {
                                    j2 = jCurrentTimeMillis;
                                    z = true;
                                }
                            } else if (z) {
                                long j3 = jCurrentTimeMillis - j2;
                                if (j3 >= 35 && j3 <= 160) {
                                    double length3 = d3 / (((d - d3) / ((double) (AcousticBackchannel.ROW_BINS.length - 1))) + 1.0E-6d);
                                    double length4 = d4 / (((d2 - d4) / ((double) (AcousticBackchannel.COL_BINS.length - 1))) + 1.0E-6d);
                                    if (length3 >= 2.8d && length4 >= 2.8d && d3 > 300000.0d && d4 > 300000.0d) {
                                        int i8 = (i4 * 6) + i6;
                                        if (jCurrentTimeMillis - j > 100 || i8 != i2) {
                                            AppLog.i("ACOUSTIC", "⚡ Acoustic ACK Packet Verified: Symbol=" + i8 + " (ratioR=" + ((int) length3) + ", ratioC=" + ((int) length4) + ")");
                                            if (this.listener == null) {
                                                i2 = i8;
                                                j = jCurrentTimeMillis;
                                                z = false;
                                            } else {
                                                this.listener.onAckReceived(i8);
                                                i2 = i8;
                                                j = jCurrentTimeMillis;
                                                z = false;
                                            }
                                        }
                                    }
                                } else if (j3 > 160) {
                                    z = false;
                                }
                            } else if (z && jCurrentTimeMillis - j2 > 170) {
                                z = false;
                            }
                        }
                    }
                } catch (Throwable th2) {
                    Log.w("SoundboardAcoustic", "Error in acoustic listenLoop: " + th2.getMessage());
                }
            }
        }
    }
}
