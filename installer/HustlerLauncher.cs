using System;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Threading;
using System.Windows.Forms;

[assembly: AssemblyTitle("HUSTler: Hoc Ky Cuoi")]
[assembly: AssemblyDescription("HUSTler: Hoc Ky Cuoi - Con Duong Bach Khoa (Nhom 10 - HUST)")]
[assembly: AssemblyCompany("Nhom 10 - Dai hoc Bach Khoa Ha Noi")]
[assembly: AssemblyProduct("HUSTler")]
[assembly: AssemblyVersion("1.0.0.0")]

static class HustlerLauncher
{
    private const string RESOURCE_NAME = "HUSTLER_PAYLOAD";
    private const string APP_FOLDER_NAME = "app-v1.0.0";

    [STAThread]
    static void Main()
    {
        Application.EnableVisualStyles();
        Application.SetCompatibleTextRenderingDefault(false);

        string baseDir = Path.Combine(
            Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
            "HUSTler",
            APP_FOLDER_NAME
        );
        string markerFile = Path.Combine(baseDir, ".ready");
        string gameExe = Path.Combine(baseDir, "HUSTler.exe");

        try
        {
            if (File.Exists(markerFile) && File.Exists(gameExe))
            {
                LaunchGame(gameExe, baseDir);
                return;
            }

            using (var splash = new SplashForm(baseDir, markerFile, gameExe))
            {
                Application.Run(splash);
                if (splash.ExtractError != null)
                {
                    MessageBox.Show(
                        "Khong the khoi dong HUSTler:\n" + splash.ExtractError.Message,
                        "HUSTler - Loi khoi dong",
                        MessageBoxButtons.OK,
                        MessageBoxIcon.Error
                    );
                    return;
                }
            }

            if (File.Exists(gameExe))
            {
                LaunchGame(gameExe, baseDir);
            }
            else
            {
                MessageBox.Show(
                    "Khong tim thay file khoi chay tro choi sau khi giai nen.",
                    "HUSTler - Loi khoi dong",
                    MessageBoxButtons.OK,
                    MessageBoxIcon.Error
                );
            }
        }
        catch (Exception ex)
        {
            MessageBox.Show(
                "Da xay ra loi khi mo HUSTler:\n" + ex.Message,
                "HUSTler - Loi khoi dong",
                MessageBoxButtons.OK,
                MessageBoxIcon.Error
            );
        }
    }

    private static void LaunchGame(string exePath, string workDir)
    {
        var psi = new ProcessStartInfo
        {
            FileName = exePath,
            WorkingDirectory = workDir,
            UseShellExecute = true
        };
        Process.Start(psi);
    }

    private sealed class SplashForm : Form
    {
        private readonly string _baseDir;
        private readonly string _markerFile;
        private readonly string _gameExe;
        private readonly ProgressBar _bar;
        private readonly Label _status;

        public Exception ExtractError { get; private set; }

        public SplashForm(string baseDir, string markerFile, string gameExe)
        {
            _baseDir = baseDir;
            _markerFile = markerFile;
            _gameExe = gameExe;

            FormBorderStyle = FormBorderStyle.None;
            StartPosition = FormStartPosition.CenterScreen;
            ClientSize = new Size(440, 148);
            BackColor = Color.FromArgb(15, 23, 42);
            TopMost = true;

            var accent = new Panel
            {
                Dock = DockStyle.Top,
                Height = 5,
                BackColor = Color.FromArgb(184, 41, 37)
            };
            Controls.Add(accent);

            var title = new Label
            {
                Text = "HUSTler: Học Kỳ Cuối",
                ForeColor = Color.White,
                Font = new Font("Segoe UI", 16f, FontStyle.Bold),
                AutoSize = false,
                TextAlign = ContentAlignment.MiddleCenter,
                Bounds = new Rectangle(16, 22, 408, 34)
            };
            Controls.Add(title);

            _status = new Label
            {
                Text = "Đang chuẩn bị trò chơi cho lần mở đầu tiên... 0%",
                ForeColor = Color.FromArgb(203, 213, 225),
                Font = new Font("Segoe UI", 9.5f, FontStyle.Regular),
                AutoSize = false,
                TextAlign = ContentAlignment.MiddleCenter,
                Bounds = new Rectangle(16, 62, 408, 24)
            };
            Controls.Add(_status);

            _bar = new ProgressBar
            {
                Style = ProgressBarStyle.Continuous,
                Minimum = 0,
                Maximum = 100,
                Value = 0,
                Bounds = new Rectangle(34, 98, 372, 20)
            };
            Controls.Add(_bar);

            Shown += (s, e) =>
            {
                var worker = new Thread(ExtractPayload) { IsBackground = true };
                worker.Start();
            };
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            base.OnPaint(e);
            using (var pen = new Pen(Color.FromArgb(51, 65, 85), 2))
            {
                e.Graphics.DrawRectangle(pen, 1, 1, ClientSize.Width - 2, ClientSize.Height - 2);
            }
        }

        private void ExtractPayload()
        {
            try
            {
                if (Directory.Exists(_baseDir))
                {
                    try { Directory.Delete(_baseDir, true); } catch { }
                }
                Directory.CreateDirectory(_baseDir);

                string fullBase = Path.GetFullPath(_baseDir);
                if (!fullBase.EndsWith(Path.DirectorySeparatorChar.ToString()))
                {
                    fullBase += Path.DirectorySeparatorChar;
                }

                var asm = Assembly.GetExecutingAssembly();
                using (Stream resStream = asm.GetManifestResourceStream(RESOURCE_NAME))
                {
                    if (resStream == null)
                    {
                        throw new InvalidOperationException("Khong tim thay du lieu tro choi ben trong file EXE.");
                    }
                    using (var archive = new ZipArchive(resStream, ZipArchiveMode.Read))
                    {
                        int total = Math.Max(1, archive.Entries.Count);
                        int done = 0;
                        int lastPct = -1;

                        foreach (var entry in archive.Entries)
                        {
                            string destPath = Path.GetFullPath(Path.Combine(_baseDir, entry.FullName));
                            if (!destPath.StartsWith(fullBase, StringComparison.OrdinalIgnoreCase))
                            {
                                continue;
                            }

                            if (string.IsNullOrEmpty(entry.Name))
                            {
                                Directory.CreateDirectory(destPath);
                            }
                            else
                            {
                                string parent = Path.GetDirectoryName(destPath);
                                if (!string.IsNullOrEmpty(parent))
                                {
                                    Directory.CreateDirectory(parent);
                                }
                                using (var entryStream = entry.Open())
                                using (var outFs = File.Create(destPath))
                                {
                                    entryStream.CopyTo(outFs);
                                }
                            }

                            done++;
                            int pct = (done * 100) / total;
                            if (pct != lastPct)
                            {
                                lastPct = pct;
                                UpdateProgress(pct);
                            }
                        }
                    }
                }

                if (File.Exists(_gameExe))
                {
                    File.WriteAllText(_markerFile, "ok");
                }
            }
            catch (Exception ex)
            {
                ExtractError = ex;
            }
            finally
            {
                try
                {
                    BeginInvoke((Action)(() => Close()));
                }
                catch { }
            }
        }

        private void UpdateProgress(int pct)
        {
            try
            {
                BeginInvoke((Action)(() =>
                {
                    _bar.Value = Math.Min(100, Math.Max(0, pct));
                    _status.Text = "Đang chuẩn bị trò chơi cho lần mở đầu tiên... " + pct + "%";
                }));
            }
            catch { }
        }
    }
}
