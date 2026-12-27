package net.createmod.catnip.data;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

/**
 * A list without doubles. Catnip's own one overrides every way to add. In TeaVM's LinkedList one way to add uses another, so an
 * entry was "already there" before it was put in, and the list stayed empty: nothing that moves could be put together.
 */
public class UniqueLinkedList<E> extends LinkedList<E> {
	private final Set<E> in = new HashSet<>();

	@Override
	public boolean contains(Object o) {
		return this.in.contains(o);
	}

	@Override
	public boolean add(E e) {
		if (!this.in.add(e)) {
			return false;
		}
		super.addLast(e);
		return true;
	}

	@Override
	public void addLast(E e) {
		this.add(e);
	}

	@Override
	public void addFirst(E e) {
		if (this.in.add(e)) {
			super.addFirst(e);
		}
	}

	@Override
	public void add(int index, E e) {
		if (this.in.add(e)) {
			this.listIterator(index).add(e);
		}
	}

	@Override
	public boolean addAll(Collection<? extends E> c) {
		boolean any = false;
		for (E e : c) {
			any |= this.add(e);
		}
		return any;
	}

	@Override
	public boolean addAll(int index, Collection<? extends E> c) {
		int at = index;
		for (E e : c) {
			if (!this.in.contains(e)) {
				this.add(at++, e);
			}
		}
		return at > index;
	}

	@Override
	public E poll() {
		E e = super.poll();
		this.in.remove(e);
		return e;
	}

	@Override
	public E removeFirst() {
		E e = super.removeFirst();
		this.in.remove(e);
		return e;
	}

	@Override
	public E removeLast() {
		E e = super.removeLast();
		this.in.remove(e);
		return e;
	}

	@Override
	public E remove(int index) {
		E e = super.remove(index);
		this.in.remove(e);
		return e;
	}

	@Override
	public boolean remove(Object o) {
		return this.in.remove(o) && super.remove(o);
	}

	@Override
	public void clear() {
		super.clear();
		this.in.clear();
	}
}
