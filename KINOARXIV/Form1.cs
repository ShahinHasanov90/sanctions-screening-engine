using System;
using System.Collections.Generic;
using System.ComponentModel;
using System.Data;
using System.Drawing;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using System.Windows.Forms;
using System.Data.SqlClient;
using System.Windows.Forms.DataVisualization.Charting;

namespace KINOARXIV
{
    public partial class Form1 : Form
    {
        public Form1()
        {
            InitializeComponent();
        }
        SqlConnection baglanti = new SqlConnection(@"Data Source=DESKTOP-4CCALSF\SQLEXPRESS01;Initial Catalog=Dbo_ELKINO;Integrated Security=True");

        private void Form1_Load(object sender, EventArgs e)
        {
            baglanti.Open();
            SqlCommand komut = new SqlCommand("Select Filmad,Filmxal from Tbl_Kino", baglanti);
            SqlDataReader oxu = komut.ExecuteReader();
            while(oxu.Read())
            {
                FILMLER.Series["FILMLER"].Points.AddXY(oxu[0], oxu[1]);

            }
            baglanti.Close();
            MessageBox.Show("hahaha");
            MessageBox.Show("hahaha");

        }

        private void FILMLER_Click(object sender, EventArgs e)
        {

        }
    }
}
