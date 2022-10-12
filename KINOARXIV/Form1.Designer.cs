namespace KINOARXIV
{
    partial class Form1
    {
        /// <summary>
        /// Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        /// Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        #region Windows Form Designer generated code

        /// <summary>
        /// Required method for Designer support - do not modify
        /// the contents of this method with the code editor.
        /// </summary>
        private void InitializeComponent()
        {
            System.Windows.Forms.DataVisualization.Charting.ChartArea chartArea1 = new System.Windows.Forms.DataVisualization.Charting.ChartArea();
            System.Windows.Forms.DataVisualization.Charting.Legend legend1 = new System.Windows.Forms.DataVisualization.Charting.Legend();
            System.Windows.Forms.DataVisualization.Charting.Series series1 = new System.Windows.Forms.DataVisualization.Charting.Series();
            this.FILMLER = new System.Windows.Forms.DataVisualization.Charting.Chart();
            ((System.ComponentModel.ISupportInitialize)(this.FILMLER)).BeginInit();
            this.SuspendLayout();
            // 
            // FILMLER
            // 
            this.FILMLER.BackColor = System.Drawing.Color.CadetBlue;
            chartArea1.Name = "ChartArea1";
            this.FILMLER.ChartAreas.Add(chartArea1);
            this.FILMLER.Dock = System.Windows.Forms.DockStyle.Fill;
            legend1.Name = "Legend1";
            this.FILMLER.Legends.Add(legend1);
            this.FILMLER.Location = new System.Drawing.Point(0, 0);
            this.FILMLER.Name = "FILMLER";
            series1.ChartArea = "ChartArea1";
            series1.Legend = "Legend1";
            series1.Name = "FILMLER";
            this.FILMLER.Series.Add(series1);
            this.FILMLER.Size = new System.Drawing.Size(822, 338);
            this.FILMLER.TabIndex = 0;
            this.FILMLER.Text = "FILMLER";
            this.FILMLER.Click += new System.EventHandler(this.FILMLER_Click);
            // 
            // Form1
            // 
            this.AutoScaleDimensions = new System.Drawing.SizeF(6F, 13F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
            this.ClientSize = new System.Drawing.Size(822, 338);
            this.Controls.Add(this.FILMLER);
            this.Name = "Form1";
            this.Text = "Form1";
            this.Load += new System.EventHandler(this.Form1_Load);
            ((System.ComponentModel.ISupportInitialize)(this.FILMLER)).EndInit();
            this.ResumeLayout(false);

        }

        #endregion

        private System.Windows.Forms.DataVisualization.Charting.Chart FILMLER;
    }
}

