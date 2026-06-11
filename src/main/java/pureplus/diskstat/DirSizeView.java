package pureplus.diskstat;

import javax.swing.JComponent;
import javax.swing.JFrame;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Graphics;
import java.awt.Font;

public class DirSizeView extends JComponent
{
	FileInfo  finfo;
	FileInfo[] cinfo;
	double[]   rate;
	Font	   lfont;
	DirSearch  searcher;
	volatile boolean    updated;

	public DirSizeView() {
		lfont = new Font("SanSerif", Font.PLAIN, 14);
		searcher = new DirSearch(this);
		searcher.start();
		updated = true;
	}

	public void setFileInfo(FileInfo info) {
		this.finfo = info;

		updateFileInfo();
	}

	public void updateFileInfo() {
		if (updated) {
			updated = false;
			this.cinfo = finfo.getChildren();

			if (this.cinfo != null) {
				calcRate(finfo);
			}
			repaint();
		}
	}

	public void calcRate(FileInfo p) {
		double total = p.getSize(searcher);
		rate = new double[cinfo.length];
		for (int i=0; i<cinfo.length; i++) {
			rate[i] = cinfo[i].getSize(searcher) / total;
		}
	}

	Color getGraphColor(int i) {
		int  base = i%7;
		int  rate = 100 + (i/7 * 10);
		Color  col;
		switch (base) {
			case 0: col = new Color(rate, rate,  255); break;
			case 1: col = new Color(rate,  255, rate); break;
			case 2: col = new Color(rate,  255,  255); break;
			case 3: col = new Color( 255, rate, rate); break;
			case 4: col = new Color( 255, rate,  255); break;
			case 5: col = new Color( 255,  255, rate); break;
			default:
			case 6: col = new Color(rate, rate, rate); break;
		}
		return col;
	}

	@Override
	public void paint(Graphics g) {
		if (finfo!=null && cinfo!=null) {
			Rectangle  bounds = getBounds();
			g.setFont(lfont);

			int  curr_y = 0;
			for (int i=0; i<cinfo.length; i++) {
				g.setColor(getGraphColor(i));

				int  h = (int)(rate[i] * (double)bounds.height);
				g.fillRect(0, curr_y, bounds.width, h);

				g.setColor(Color.black);
				if (h > 20) {
					int  str_y;
					str_y = curr_y+18;

					String  fsizestr;
					double  fsize = cinfo[i].getSize(searcher);
					if (fsize>1024*1024*1024) {
						fsizestr = String.format("%.4f GiB", fsize/1024/1024/1024);
					} else if (fsize>1024*1024) {
						fsizestr = String.format("%.4f MiB", fsize/1024/1024);
					} else if (fsize>1024) {
						fsizestr = String.format("%.4f KiB", fsize/1024);
					} else {
						fsizestr = String.format("%.0f B", fsize);
					}
					g.drawString(cinfo[i].getName()+" size: "+fsizestr, 10, str_y);
				}

				curr_y += h;
			}
		}

		if (!updated) {
			updated = true;
		}
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(200,400);
	}

	public static void main(String[] args) {
		FileInfo  info = new FileInfo(args[0]);
		DirSizeView   view = new DirSizeView();
		JFrame  frm = new JFrame("FSize");
		frm.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frm.setContentPane(view);
		frm.pack();
		view.setFileInfo(info);
		frm.setVisible(true);
	}
}
