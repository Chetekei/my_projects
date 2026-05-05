class solution
{
public:

	bool ispalidrome(int x)
	{
		int i, l_d, backward = 0;
		i = x;
		while(x > 0)
		{
			l_d = x % 10;
			backward = (backward * 10) + l_d;
			x = x / 10;
		}
		if(i == backward)
		{
			return true;
		}
	}
}