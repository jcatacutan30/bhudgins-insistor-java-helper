package Insistor;

public abstract class InsistAction<T> {
	
	Object[] params;
	
	public InsistAction(Object ...params) {
		this.params = params;
	}
	
	public T start() throws Exception {
		return action(params);
	}
	
	protected abstract T action(Object ...param) throws Exception;
}
