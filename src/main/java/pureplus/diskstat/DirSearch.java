package pureplus.diskstat;

import java.io.*;
import java.util.LinkedList;

public class DirSearch
{
	LinkedList<FileInfo>  que;
	Object     monitor;
	SearchThread     th;
	DirSizeView      view;
	volatile boolean running;

	public DirSearch(DirSizeView v) {
		que = new LinkedList<>();
		monitor = new Object();
		th = new SearchThread();
		view = v;
	}

	public void start() {
		th.start();
	}

	public void addDir(FileInfo info) {
		synchronized (monitor) {
			que.add(info);
			monitor.notifyAll();
		}
	}

	class SearchThread extends Thread
	{
		@Override
		public void run() {
			running = true;
			while(running) {
				try {
					synchronized (monitor) {
						if (que.isEmpty()) {
							monitor.wait();
						}
					}
				} catch(InterruptedException e) {
				}

				FileInfo  finfo = que.get(0);
				if (finfo!=null) {
					que.remove(finfo);
					FileInfo[] ichild = finfo.getChildren();
					int  sz = 0;
					if (ichild!=null) {
						for (FileInfo info : ichild) {
							sz += info.getSize(DirSearch.this);
						}
						//System.out.println("update: "+finfo.getName() + " size= "+sz);
						if (finfo!=null) finfo.addSize(sz);
						if (view!=null)  view.updateFileInfo();
					}
				}
			}
		}
	}
}


