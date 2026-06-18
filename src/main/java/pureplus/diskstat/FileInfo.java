package pureplus.diskstat;

import java.io.File;

public class FileInfo
{
	File path;
	long size;
	FileInfo[]  children;
	FileInfo    parent;

	public String getName() {
		return path.getName();
	}

	public long getSize(DirSearch ser) {
		if (size<0) {
			calcSize(path, ser);
		}
		//System.out.println(getName() + ": " + this.size);
		return this.size;
	}

	public void calcSize(File path, DirSearch searcher) {
		if (path.isFile()) {
			this.size = path.length();
		} else if (path.isDirectory()) {
			this.size = 0;
			searcher.addDir(this);
		} else {
			this.size = 0;
		}
	}

	public void setSize(long sz) {
		this.size = sz;
	}

	public void addSize(long sz) {
		this.size += sz;

		FileInfo  p = getParent();
		if (p!=null) {
			p.addSize(sz);
		}
	}

	public FileInfo[] getChildren() {
		if (path.isDirectory()) {
			if (this.children == null) {
				File[] fchild = path.listFiles();
				if (fchild!=null) {
					this.children = new FileInfo[fchild.length];
					for (int i=0; i<fchild.length; i++) {
						FileInfo  ich = new FileInfo(fchild[i]);
						this.children[i] = ich;
						ich.setParent(this);
					}
				}
			}
			return this.children;
		}
		return null;
	}

	public FileInfo(File file) {
		path = file;
		size = -1;
		children = null;
		parent = null;
	}

	public FileInfo(String path) {
		this(new File(path));
	}

	public void setParent(FileInfo p) {
		this.parent = p;
	}

	public FileInfo getParent() {
		return this.parent;
	}

	public static void main(String[] args) {
		FileInfo   inf = new FileInfo(args[0]);
		DirSearch  searcher = new DirSearch(null);
		System.out.println("size= " + inf.getSize(searcher));
	}
}

