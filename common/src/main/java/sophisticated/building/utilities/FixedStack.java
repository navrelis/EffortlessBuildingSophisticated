package sophisticated.building.utilities;

//Stack with fixed size. Removes (overwrites) oldest element on push.
public class FixedStack<T> {
	private final T[] stack;
	private final int size;
	private int top;
	private int filled = 0; //how many valid items are in the stack

	public FixedStack(T[] stack) {
		this.stack = stack;
		this.top = 0;
		this.size = stack.length;
	}

	public void push(T object) {
		if (top == stack.length)
			top = 0;

		stack[top] = object;
		top++;

		if (filled < size)
			filled++;
	}

	public T pop() {
		if (filled <= 0) return null;

		if (top - 1 < 0)
			top = size;

		top--;
		T object = stack[top];
		filled--;

		return object;
	}

	//The oldest element, removed (null when empty); the others stay in order
	public T removeOldest() {
		if (filled <= 0) return null;
		int oldest = ((top - filled) % size + size) % size;
		T object = stack[oldest];
		stack[oldest] = null;
		filled--;
		return object;
	}

	//The elements, oldest first
	public java.util.List<T> elements() {
		java.util.List<T> list = new java.util.ArrayList<>(filled);
		for (int i = 0; i < filled; i++) list.add(stack[((top - filled + i) % size + size) % size]);
		return list;
	}

	public void clear() {
		top = 0;
		filled = 0;
	}

	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return filled <= 0;
	}
}
