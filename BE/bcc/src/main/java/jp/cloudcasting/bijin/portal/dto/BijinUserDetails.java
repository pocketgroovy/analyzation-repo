package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.security.core.authority.AuthorityUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class BijinUserDetails extends org.springframework.security.core.userdetails.User {
	private static final String MODEL = "MODEL";
	private static final String AGENT = "AGENT";
    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String MANAGE_ADMIN = "MANAGE_ADMIN";
	private static final Map<Integer, String> USER_TYPE_ID_ROLE_MAP = createUserTypeIdToRoleMap();
	private static Map<Integer, String> createUserTypeIdToRoleMap() {
		Map<Integer, String> map = new HashMap<Integer, String>();
		map.put(0, "ADMIN");
		map.put(9, "ALLIANCE");
		map.put(1, "CLIENT");
		map.put(2, MODEL);
		map.put(3, "ORGANIZER");

		return Collections.unmodifiableMap(map);
	}

	private static final String ROLE_PREFIX = "ROLE_";
	private final String role;
	private final Object authObject;
	
	private BijinUserDetails(final String email, final String password, final String role, final Object authObject) {
		super(email, password, AuthorityUtils.createAuthorityList(ROLE_PREFIX + role, Constants.User.Role.USER));
		this.role = role;
		this.authObject = authObject;
	}

	private static String getRole(final UserForLogin user) {
		return USER_TYPE_ID_ROLE_MAP.get(Byte.toUnsignedInt(user.getTypeId()));
	}
	
	public BijinUserDetails(final UserForLogin user) {
			this(user.getEmail(), user.getPassword(), getRole(user), new AuthUserDto(user));
	}

	public BijinUserDetails(final UserForLogin user, Integer adminRole) {
		this(user.getEmail(), user.getPassword(), getRole(user), new AuthUserDto(user, adminRole));
	}

	public BijinUserDetails(final String email, final String password, final AuthModelDto dto) {
		this(email, password, MODEL, dto);
	}

	public BijinUserDetails(final String email, final String password, final AuthUserDto dto) {
		this(email, password, AGENT, dto);
	}

    public BijinUserDetails(final String email, final String password, final AuthUserDto dto, final boolean superUser) {
    		this(email, password, SUPER_ADMIN, dto);
    }

    public BijinUserDetails(final String email, final String password, final AuthUserDto dto, final boolean superUser, final boolean manageUser) {
		this(email, password, MANAGE_ADMIN, dto);
    }

	public Object getAuthObject() {
		return authObject;
	}
}
