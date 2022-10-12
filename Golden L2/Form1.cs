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

namespace Golden_L2
{
    public partial class Form1 : Form
    {
        public Form1()
        {
            InitializeComponent();
        }
        SqlConnection baglanti = new SqlConnection(@"Data Source=DESKTOP-4CCALSF\SQLEXPRESS01;Initial Catalog=Dbo_ELKINO;Integrated Security=True");
        private void button1_Click(object sender, EventArgs e)
        {
            string s1, s2, v1, v2;
            s1 = textBox2.Text;
            s2 = textBox3.Text;
            v1 = textBox4.Text;
            v2 = textBox5.Text;
            try
            {
                baglanti.Open();
                SqlCommand komut = new SqlCommand("Create Table " + textBox1.Text + "(" + s1 + " " + v1 + " , " + s2 + " " + v2 + ")" + baglanti);
                baglanti.Close();
                MessageBox.Show("Tablo yaradildi");
            }
            catch (Exception)
            {

                throw;
            }


        }

        private void Form1_Load(object sender, EventArgs e)
        {

        }

        private void textBox1_TextChanged(object sender, EventArgs e)
        {

        }
    }
}
