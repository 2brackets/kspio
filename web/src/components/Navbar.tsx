import { LuLogOut, LuMenu, LuMoon, LuSettings, LuSun, LuUsers, LuInfo } from 'react-icons/lu'
import type { LoginResponse } from '../api/AuthApi'
import UserAvatar from './UserAvatar'
import { Link } from 'react-router-dom'
import logo from '../assets/logo.png'

type NavbarProps = {
  user: LoginResponse | null
  onLogout: () => Promise<void>
  logoutError: string | null
}

function Navbar({ user, onLogout, logoutError }: NavbarProps) {

  return (
    <div className="navbar brand-surface shadow-sm">
        <div className="flex-1 pl-4 text-left">
            <a className="inline-flex items-center gap-2 text-xl font-bold">
                <Link to="/">
                    <img src={logo} 
                        alt="Sendhush" 
                        className="h-10 w-auto"/>
                </Link> 
            </a>
        </div>      
        <div className="flex flex-none items-center gap-4 pr-4">
            {user && (
                <Link to="profile" aria-label="Profile" >
                    <UserAvatar
                        firstName={user.firstName}
                        lastName={user.lastName}
                        size='SMALL'
                    />
                </Link>
            )}
            <div className="dropdown dropdown-end">
                <button type="button" tabIndex={0} className="btn btn-square brand-icon-button" aria-label="Menu" aria-haspopup="menu">
                    <LuMenu className="h-6 w-6"/>
                </button>
                <ul tabIndex={0} className="menu dropdown-content navbar-menu z-10 mt-3 w-64 rounded-box p-2 shadow" role="menu">
                    <li role="none" className="navbar-theme-row">
                        <label className="flex cursor-pointer items-center justify-end gap-1 navbar-theme-toggle">
                            <LuMoon className="h-4 w-4" />
                            <input type="checkbox" value="light" className="toggle toggle-xs theme-controller" />
                            <LuSun className="h-4 w-4" />
                        </label>
                    </li>
                    <div className="h-px bg-base-content/10 my-1" />
                    {user?.role === 'ADMIN' && (
                        <>
                            <li role="none">
                                <Link to="/admin/users" className="navbar-menu-item" role="menuitem">
                                    <LuUsers  className="h-5 w-5" aria-hidden="true" />
                                    User management
                                </Link>
                            </li>
                            <li role="none">
                                <Link to="/" className="navbar-menu-item" role="menuitem">
                                    <LuSettings  className="h-5 w-5" aria-hidden="true" />
                                    Settings
                                </Link>
                            </li>
                            <div className="h-px bg-base-content/10 my-1" />
                        </>
                    )}
                    <li role="none">
                        <Link to="/about" className="navbar-menu-item" role="menuitem">
                            <LuInfo  className="h-5 w-5" aria-hidden="true" />
                            About
                        </Link>
                    </li>
                    <div className="h-px bg-base-content/10 my-1" />
                    {user && (
                        <li role="none">
                            <button
                                type="button"
                                className="navbar-menu-item"
                                role="menuitem"
                                onClick={() => void onLogout()}
                            >
                                <LuLogOut className="h-5 w-5" aria-hidden="true" />
                                Log out
                            </button>
                        </li>
                    )}
                    {logoutError && (
                        <li role="none">
                            <div className="alert alert-error" role="alert">
                                {logoutError}
                            </div>
                        </li>
                    )}
                </ul>
            </div>
        </div>
    </div>
  )
}
export default Navbar;